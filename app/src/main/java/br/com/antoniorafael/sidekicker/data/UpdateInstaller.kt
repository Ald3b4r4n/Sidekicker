package br.com.antoniorafael.sidekicker.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import br.com.antoniorafael.sidekicker.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Atualização pelo próprio app: confere o APK da release (SHA-256 publicado, pacote, versão e
 * assinatura) e abre o instalador do Android. O download fica com [UpdateDownloads].
 *
 * O Android sempre pede a confirmação do usuário; instalação silenciosa não existe
 * para apps fora da Play Store.
 */
class UpdateInstaller(private val context: Context) {

    class UpdateException(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause)

    enum class Reason { NETWORK, CHECKSUM, WRONG_PACKAGE, NOT_NEWER, SIGNATURE, NO_APK }

    /** Permissão "Instalar apps desconhecidos" concedida ao Sidekicker? */
    fun canInstall(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    /** Abre a tela do sistema para permitir que o Sidekicker instale apps. */
    fun openInstallPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    /** Remove APKs de atualizações antigas que ficaram no cache (até a 1.2.2 o download ia para lá). */
    fun cleanup() {
        runCatching { File(context.cacheDir, "updates").listFiles()?.forEach { it.delete() } }
    }

    /**
     * Confere o APK baixado: tamanho, SHA-256 publicado na release (quando houver), pacote,
     * versão e assinatura. Apaga o arquivo se ele não servir.
     */
    suspend fun verify(apk: File, sha256Url: String?) = withContext(Dispatchers.IO) {
        if (!apk.isFile || apk.length() == 0L || apk.length() > MAX_BYTES) {
            apk.delete()
            throw UpdateException(Reason.NETWORK)
        }
        val expectedSha = sha256Url?.let { url ->
            runCatching { parseSha256(open(url).use { it.readBytes().toString(Charsets.UTF_8) }) }.getOrNull()
        }
        if (expectedSha != null && sha256Hex(apk) != expectedSha) {
            apk.delete()
            throw UpdateException(Reason.CHECKSUM)
        }
        verifyPackage(apk)
    }

    /** Confere se o APK é do Sidekicker, mais novo que o instalado e assinado com a mesma chave. */
    private fun verifyPackage(apk: File) {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES
        else PackageManager.GET_SIGNATURES
        val archive = pm.getPackageArchiveInfo(apk.path, flags)
            ?: run { apk.delete(); throw UpdateException(Reason.WRONG_PACKAGE) }
        if (archive.packageName != context.packageName) {
            apk.delete()
            throw UpdateException(Reason.WRONG_PACKAGE)
        }
        if (versionCode(archive) <= BuildConfig.VERSION_CODE.toLong()) throw UpdateException(Reason.NOT_NEWER)

        val installed = pm.getPackageInfo(context.packageName, flags)
        val a = signatures(archive)
        val b = signatures(installed)
        // Se o sistema não informar a assinatura do arquivo, o próprio instalador fará a checagem.
        if (a.isNotEmpty() && b.isNotEmpty() && a != b) {
            apk.delete()
            throw UpdateException(Reason.SIGNATURE)
        }
    }

    /** Abre o instalador do Android com o APK baixado. */
    fun install(apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** GET com redirecionamentos (o GitHub manda os assets para outro host HTTPS). */
    private fun connect(url: String): HttpURLConnection {
        var current = url
        repeat(5) {
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", USER_AGENT)
            }
            when (val code = conn.responseCode) {
                in 200..299 -> return conn
                301, 302, 303, 307, 308 -> {
                    val next = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (next == null || !next.startsWith("https://")) throw UpdateException(Reason.NETWORK)
                    current = next
                }
                else -> {
                    conn.disconnect()
                    throw UpdateException(Reason.NETWORK, IllegalStateException("HTTP $code"))
                }
            }
        }
        throw UpdateException(Reason.NETWORK)
    }

    private fun open(url: String): InputStream {
        val conn = connect(url)
        return object : java.io.FilterInputStream(conn.inputStream) {
            override fun close() {
                super.close()
                conn.disconnect()
            }
        }
    }

    companion object {
        private const val MAX_BYTES = 100L * 1024 * 1024
        private const val USER_AGENT = "Sidekicker-Android"

        /** Lê o hash do arquivo .sha256 no formato "hash  nome-do-arquivo". */
        fun parseSha256(text: String): String? =
            text.trim().split(Regex("\\s+")).firstOrNull()?.lowercase()?.takeIf { it.matches(Regex("[0-9a-f]{64}")) }

        fun sha256Hex(file: File): String = file.inputStream().use { sha256Hex(it) }

        private fun sha256Hex(input: InputStream): String {
            val md = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        private fun sha256Hex(bytes: ByteArray): String = sha256Hex(bytes.inputStream())

        @Suppress("DEPRECATION")
        private fun versionCode(info: PackageInfo): Long =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()

        @Suppress("DEPRECATION")
        private fun signatures(info: PackageInfo): Set<String> {
            val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.signingInfo?.let { if (it.hasMultipleSigners()) it.apkContentsSigners else it.signingCertificateHistory }
            } else {
                info.signatures
            }
            return sigs.orEmpty().map { sha256Hex(it.toByteArray()) }.toSet()
        }
    }
}
