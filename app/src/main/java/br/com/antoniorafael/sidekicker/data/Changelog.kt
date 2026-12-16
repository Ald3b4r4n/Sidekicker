package br.com.antoniorafael.sidekicker.data

import java.util.Locale

/** Histórico exibido em Sobre > Versões. Mantenha em sincronia com CHANGELOG.md. */
data class ReleaseNote(
    val version: String,
    val date: String,
    val pt: List<String>,
    val en: List<String>,
) {
    fun notes(locale: Locale = Locale.getDefault()): List<String> =
        if (locale.language == "pt") pt else en
}

val Changelog: List<ReleaseNote> = listOf(
    ReleaseNote(
        version = "1.3.5",
        date = "2026-12-15",
        pt = listOf(
            "A sidebar tenta voltar sozinha em cerca de 15 minutos se o sistema a encerrar",
            "Atalho para o Início automático em aparelhos Xiaomi",
            "Memória devolvida mais cedo e uso de memória no log",
        ),
        en = listOf(
            "The sidebar tries to come back within about 15 minutes if the system closes it",
            "Autostart shortcut on Xiaomi devices",
            "Memory given back sooner, and memory usage in the log",
        ),
    ),
    ReleaseNote(
        version = "1.3.4",
        date = "2026-12-14",
        pt = listOf(
            "Corrigido: a alça podia continuar escondida depois de sair da tela cheia",
            "Log mais limpo e com um período maior",
        ),
        en = listOf(
            "Fixed: the handle could stay hidden after leaving full screen",
            "Cleaner log covering a longer period",
        ),
    ),
    ReleaseNote(
        version = "1.3.3",
        date = "2026-12-14",
        pt = listOf(
            "Enviar log na tela Sobre: erros e encerramentos em um arquivo para compartilhar",
            "A sidebar não se desliga mais por falhas momentâneas e tenta se religar se o Android a parar",
            "A alça volta mesmo se o painel travar ao fechar",
            "Atividade da sidebar na tela Sobre: quando ligou, parou ou se escondeu, e por quê",
        ),
        en = listOf(
            "Send log on the About screen: errors and shutdowns in a file you can share",
            "The sidebar no longer turns off over momentary glitches and tries to restart if Android stops it",
            "The handle comes back even if the panel gets stuck while closing",
            "Sidebar activity on the About screen: when it started, stopped or hid, and why",
        ),
    ),
    ReleaseNote(
        version = "1.3.2",
        date = "2026-12-14",
        pt = listOf(
            "Menos memória em segundo plano: os ícones são liberados depois que o painel fecha",
            "Últimos encerramentos: atualizações identificadas e até 10 itens na lista",
        ),
        en = listOf(
            "Less memory in the background: icons are released after the panel closes",
            "Recent shutdowns: updates are identified, and up to 10 entries are listed",
        ),
    ),
    ReleaseNote(
        version = "1.3.1",
        date = "2026-12-14",
        pt = listOf(
            "Corrigido: a sidebar não voltava depois de ser encerrada pelo sistema",
            "Últimos encerramentos do app, com o motivo, na tela Sobre (Android 11+)",
        ),
        en = listOf(
            "Fixed: the sidebar didn't come back after being closed by the system",
            "Recent app shutdowns, with the reason, on the About screen (Android 11+)",
        ),
    ),
    ReleaseNote(
        version = "1.3.0",
        date = "2026-12-14",
        pt = listOf(
            "A alça some quando um jogo, vídeo ou outro app está em tela cheia (opcional em Aparência)",
            "O download de atualizações continua em segundo plano, com progresso na barra de notificações",
            "Nova seção do desenvolvedor na tela Sobre",
        ),
        en = listOf(
            "The handle hides while a game, video or other app is in full screen (optional under Appearance)",
            "Update downloads keep going in the background, with progress in the notification bar",
            "New developer section on the About screen",
        ),
    ),
    ReleaseNote(
        version = "1.2.2",
        date = "2026-12-04",
        pt = listOf("Novo ícone \"Quick Panel\": celular com o painel lateral deslizando por cima"),
        en = listOf("New \"Quick Panel\" icon: a phone with the side panel sliding over it"),
    ),
    ReleaseNote(
        version = "1.2.1",
        date = "2026-12-04",
        pt = listOf(
            "Corrigida a vibração ao abrir a sidebar em aparelhos que silenciavam a vibração de toque (ex.: HyperOS)",
            "Força da vibração ajustável: Leve, Média ou Forte",
        ),
        en = listOf(
            "Fixed the opening vibration on devices that muted touch vibration (e.g. HyperOS)",
            "Adjustable vibration strength: Light, Medium or Strong",
        ),
    ),
    ReleaseNote(
        version = "1.2.0",
        date = "2026-12-04",
        pt = listOf(
            "22 cores prontas para a alça e o painel",
            "Seletor de cor por espectro, com campo hexadecimal",
            "Favoritos em ordem alfabética por padrão (ordem manual opcional em Aparência)",
            "Novo ícone do app",
        ),
        en = listOf(
            "22 preset colors for the handle and panel",
            "Spectrum color picker with hex input",
            "Favorites sorted alphabetically by default (manual order optional in Appearance)",
            "New app icon",
        ),
    ),
    ReleaseNote(
        version = "1.1.1",
        date = "2026-12-04",
        pt = listOf(
            "Vibração curta ao abrir a sidebar pela alça",
            "Vibração mais forte ao segurar a alça para arrastar",
            "Funciona mesmo em sistemas que ignoram a vibração de toque em overlays (ex.: HyperOS)",
        ),
        en = listOf(
            "Short vibration when opening the sidebar from the handle",
            "Stronger vibration when long-pressing the handle to drag it",
            "Works even on systems that ignore touch haptics in overlays (e.g. HyperOS)",
        ),
    ),
    ReleaseNote(
        version = "1.1.0",
        date = "2026-12-04",
        pt = listOf(
            "Atualização pelo próprio app: baixa, verifica (SHA-256 e assinatura) e instala a nova versão",
            "Verificação automática de nova versão ao abrir o app",
            "O aviso \"exibido sobre outros apps\" não reaparece mais a cada abertura da sidebar",
        ),
        en = listOf(
            "In-app updates: downloads, verifies (SHA-256 and signature) and installs the new version",
            "Automatic new-version check when the app opens",
            "The \"displayed over other apps\" notice no longer pops up on every sidebar open",
        ),
    ),
    ReleaseNote(
        version = "1.0.1",
        date = "2026-12-04",
        pt = listOf(
            "\"Bateria sem restrições\" agora abre o diálogo do sistema para executar sempre em segundo plano",
            "Corrige o item que continuava pedindo permissão em aparelhos ColorOS (OPPO, Realme, OnePlus)",
        ),
        en = listOf(
            "\"Unrestricted battery\" now opens the system dialog to always run in the background",
            "Fixes the item that kept asking for permission on ColorOS devices (OPPO, Realme, OnePlus)",
        ),
    ),
    ReleaseNote(
        version = "1.0.0",
        date = "2026-12-04",
        pt = listOf(
            "Lançamento inicial do Sidekicker",
            "Alça na borda da tela: deslize ou toque para abrir a sidebar",
            "Sidebar com favoritos, todos os apps e busca instantânea",
            "Favoritos com ordem personalizada (toque e segure no painel para fixar)",
            "Alça configurável: lado, posição, tamanho, opacidade e cor",
            "Segure e arraste a alça para reposicioná-la",
            "Suporte a perfil de trabalho",
            "Tema claro/escuro, cores dinâmicas e layout adaptado para tablets",
            "Verificação de novas versões pelo GitHub Releases",
        ),
        en = listOf(
            "Initial Sidekicker release",
            "Edge handle: swipe or tap to open the sidebar",
            "Sidebar with favorites, all apps and instant search",
            "Favorites with custom order (long-press in the panel to pin)",
            "Configurable handle: side, position, size, opacity and color",
            "Long-press and drag the handle to move it",
            "Work profile support",
            "Light/dark theme, dynamic colors and tablet-friendly layout",
            "Update check through GitHub Releases",
        ),
    ),
)
