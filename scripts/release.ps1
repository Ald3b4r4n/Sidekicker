<#
.SYNOPSIS
  Gera o APK assinado e publica um GitHub Release a partir de version.properties.

.DESCRIPTION
  1. Lê versionName de version.properties (tag = v<versionName>)
  2. Compila o release com Gradle (sem Android Studio)
  3. Copia para dist/Sidekicker-v<versao>.apk e gera o .sha256
  4. Extrai as notas da seção correspondente do CHANGELOG.md
  5. Cria a tag Git, envia e publica o release com o APK anexado (gh CLI)

.EXAMPLE
  .\scripts\release.ps1
  .\scripts\release.ps1 -Draft
#>
param(
    [switch]$SkipBuild,
    [switch]$Draft
)

$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

$props = ConvertFrom-StringData ((Get-Content version.properties | Where-Object { $_ -notmatch '^\s*#' }) -join "`n")
$version = $props.versionName
$tag = "v$version"
Write-Host "Sidekicker $tag (versionCode $($props.versionCode))" -ForegroundColor Cyan

if (-not (Test-Path keystore.properties)) { throw 'keystore.properties ausente: o release precisa ser assinado.' }
if (git tag -l $tag) { throw "A tag $tag já existe. Atualize version.properties antes de lançar." }
if (git status --porcelain) { throw 'Há alterações não commitadas. Faça o commit antes de lançar.' }

if (-not $SkipBuild) {
    .\gradlew.bat clean assembleRelease --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Build de release falhou.' }
}

New-Item -ItemType Directory -Force dist | Out-Null
$apk = "dist/Sidekicker-$tag.apk"
Copy-Item app/build/outputs/apk/release/app-release.apk $apk -Force
$hash = (Get-FileHash $apk -Algorithm SHA256).Hash.ToLower()
"$hash  Sidekicker-$tag.apk" | Set-Content -Encoding ascii "$apk.sha256"

$changelog = Get-Content CHANGELOG.md -Raw
$match = [regex]::Match($changelog, "(?ms)^## \[$([regex]::Escape($version))\][^\n]*\n(.*?)(?=^## \[|\z)")
$notes = if ($match.Success) { $match.Groups[1].Value.Trim() } else { "Sidekicker $tag" }
$notes += "`n`n---`n**SHA-256** ``Sidekicker-$tag.apk``: ``$hash``"
$notesFile = "dist/notes-$tag.md"
$notes | Set-Content -Encoding utf8 $notesFile

git tag -a $tag -m "Sidekicker $tag"
git push origin $tag

$ghArgs = @('release', 'create', $tag, $apk, "$apk.sha256", '--title', "Sidekicker $tag", '--notes-file', $notesFile)
if ($Draft) { $ghArgs += '--draft' }
gh @ghArgs
if ($LASTEXITCODE -ne 0) { throw 'gh release create falhou.' }

Write-Host "Publicado: $tag" -ForegroundColor Green
