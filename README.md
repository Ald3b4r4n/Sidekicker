<div align="center">

<img src="docs/logo.svg" width="120" alt="Sidekicker logo" />

# Sidekicker

**Seus apps a um deslize da borda · Your apps, one swipe from the edge**

[![Release](https://img.shields.io/github/v/release/Ald3b4r4n/Sidekicker?color=7C5CFF&label=release)](https://github.com/Ald3b4r4n/Sidekicker/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Ald3b4r4n/Sidekicker/total?color=22D3EE)](https://github.com/Ald3b4r4n/Sidekicker/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-10B981)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

[🇧🇷 Português](#-português) · [🇺🇸 English](#-english)

</div>

---

## 🇧🇷 Português

O **Sidekicker** é uma sidebar de borda para Android, de código aberto. Uma alça discreta fica na lateral da tela: deslize para dentro (ou toque nela) e um painel com seus apps favoritos, todos os apps e uma busca instantânea aparece **por cima de qualquer app**. Sem anúncios e sem rastreamento.

### ✨ Recursos

- **Alça na borda**: deslize para dentro ou toque para abrir; toque e segure e arraste para reposicionar.
- **Painel com Favoritos e Todos**: grade responsiva, de 3 a 6 colunas, com ou sem nomes.
- **Busca instantânea** que ignora acentos ("camera" encontra "Câmera"); a tecla *Ir* abre o primeiro resultado.
- **Favoritos em ordem alfabética**: toque e segure um app no painel para fixar; a lista fica em A–Z automaticamente, ou em ordem manual (setas na aba *Apps*) se preferir.
- **Totalmente personalizável**: lado, posição, altura, largura de toque e opacidade da alça, 22 cores prontas e um **seletor de cor por espectro** (com código hex).
- **Tema claro, escuro ou do sistema**, cores dinâmicas (Material You) e layout que se adapta a celulares, tablets e paisagem.
- **Some em tela cheia**: a alça desaparece em jogos e vídeos e volta sozinha (opcional).
- **Perfil de trabalho** suportado (apps com o selo de trabalho aparecem normalmente).
- **Liga sozinho** após reiniciar o aparelho.
- **Sistema de versões**: a tela *Sobre* mostra o histórico de versões.
- **Atualização pelo próprio app**: ao abrir, o Sidekicker verifica o GitHub Releases; um toque baixa o APK, confere SHA-256, pacote, versão e assinatura, e abre o instalador do Android.

### 📥 Download

Baixe o APK mais recente em **[Releases](https://github.com/Ald3b4r4n/Sidekicker/releases/latest)** e instale (permita "instalar apps desconhecidos" para o navegador ou gerenciador de arquivos). Cada release traz o `.sha256` do APK para conferência.

### 🔐 Permissões e por quê

| Permissão | Para quê |
|---|---|
| Sobrepor a outros apps (`SYSTEM_ALERT_WINDOW`) | Desenhar a alça e o painel sobre os outros apps (**obrigatória**) |
| Serviço em primeiro plano (`specialUse`) | Manter a alça disponível enquanto você usa o celular |
| Notificações | Exibir a notificação do serviço, com atalhos *Abrir* e *Parar* |
| Iniciar com o sistema | Religar a sidebar após reiniciar |
| Ignorar otimização de bateria | Pedir, pelo diálogo do sistema, para a sidebar não ser fechada em segundo plano |
| Internet | **Somente** para consultar e baixar novas versões do GitHub |
| Instalar apps desconhecidos | Abrir o instalador do Android com a atualização baixada (você sempre confirma) |

A lista de apps é obtida via `LauncherApps` + `<queries>` (só apps com ícone no launcher), **sem** `QUERY_ALL_PACKAGES`. Nada sai do aparelho.

### 🚀 Como usar

1. Abra o Sidekicker, toque em **Permitir** em *Sobrepor a outros apps* e ative o interruptor.
2. Deslize a partir da borda direita (padrão) para abrir a sidebar.
3. Em **Apps**, marque seus favoritos com a ⭐. Eles ficam em ordem alfabética; para ordenar à mão, escolha *Manual* em **Aparência → Ordem dos favoritos** e use as setas.
4. Em **Aparência**, ajuste a alça e o painel; a prévia mostra o resultado em tempo real.

> O aviso "Sidekicker exibido sobre outros apps" é do próprio Android. Para escondê-lo, toque e segure a notificação e desative essa categoria.

> Dica: em aparelhos Xiaomi, Samsung, Huawei e afins, coloque o Sidekicker como **bateria sem restrições** para o sistema não fechar o serviço. Na Xiaomi, ligue também o **Início automático** (atalho na tela inicial do app).

### 🛠️ Compilar (só terminal, sem Android Studio)

Requisitos: **JDK 17+** e **Android SDK** com a plataforma 37 (`ANDROID_HOME` apontando para o SDK). O Gradle Wrapper baixa o resto.

```powershell
git clone https://github.com/Ald3b4r4n/Sidekicker.git
cd Sidekicker
.\gradlew.bat assembleDebug        # APK de debug: app/build/outputs/apk/debug/
.\gradlew.bat assembleRelease      # APK de release (assinado se houver keystore.properties)
```

No Linux/macOS, use `./gradlew`.

Para assinar o release, crie `keystore.properties` na raiz (ele **não** vai para o Git):

```properties
storeFile=keystore/sidekicker-release.jks
storePassword=...
keyAlias=sidekicker
keyPassword=...
```

### 🏷️ Versionamento e releases

O projeto segue **[Semantic Versioning](https://semver.org/lang/pt-BR/)**. A versão tem uma fonte única: [`version.properties`](version.properties).

1. Atualize `versionName` (ex.: `1.1.0`) e incremente `versionCode` em `version.properties`.
2. Adicione a seção da versão no [`CHANGELOG.md`](CHANGELOG.md) e em `app/.../data/Changelog.kt` (tela *Sobre*).
3. Faça o commit e rode:

```powershell
.\scripts\release.ps1
```

O script compila o release com Gradle, gera `dist/Sidekicker-vX.Y.Z.apk` e o `.sha256`, cria a tag `vX.Y.Z` e publica o **GitHub Release** com as notas do CHANGELOG. O app instalado detecta a nova versão sozinho ao abrir e se atualiza com um toque.

### 🧱 Arquitetura

```
app/src/main/java/br/com/antoniorafael/sidekicker/
├── SidekickerApp.kt          # Application: repositórios compartilhados
├── MainActivity.kt           # Tela de configurações (Compose)
├── MainViewModel.kt
├── data/
│   ├── SettingsRepository.kt # Preferências (DataStore)
│   ├── AppRepository.kt      # Apps via LauncherApps + cache de ícones
│   ├── UpdateChecker.kt      # Última versão no GitHub Releases
│   └── Changelog.kt          # Histórico exibido no app
├── overlay/
│   ├── SidebarService.kt     # Foreground service + WindowManager
│   ├── EdgeHandleView.kt     # Alça: gestos, toque, arrastar
│   ├── SidebarPanel.kt       # Painel em Compose (overlay)
│   ├── PanelRootView.kt      # Voltar / perda de foco fecham o painel
│   ├── OverlayOwner.kt       # Lifecycle/SavedState para Compose fora de Activity
│   └── BootReceiver.kt
└── ui/                       # Tema, componentes e telas (Início, Apps, Aparência, Sobre)
```

Stack: Kotlin 2.4 · Jetpack Compose (Material 3) · DataStore · Coroutines/Flow · AGP 9 · Gradle 9 · minSdk 26 · targetSdk 37.

O estudo de referência feito com o REA (engenharia reversa estática de dois apps do gênero) está em [`docs/ANALISE-REA.md`](docs/ANALISE-REA.md). Nenhum código de terceiros foi copiado.

### 👨‍💻 Desenvolvedor

Criado por **Antônio Rafael**, CEO da A&R Software Development e engenheiro de software.

- 🌐 Site pessoal: **[antoniorafael.com.br](https://www.antoniorafael.com.br/)**
- 🏢 Empresa: **[AR Software Development](https://www.arsoftwaredevelopment.com.br/)** (software house para sistemas web, apps, automações e MVPs)

### 📄 Licença

[MIT](LICENSE) © 2026 Antônio Rafael

---

## 🇺🇸 English

**Sidekicker** is an open-source edge sidebar for Android. A subtle handle sits on the side of the screen: swipe inward (or tap it) and a panel with your favorite apps, every app and instant search slides in **on top of any app**. No ads, no tracking.

### ✨ Features

- **Edge handle**: swipe inward or tap to open; long-press and drag to move it.
- **Favorites and All tabs**: responsive grid, 3 to 6 columns, with or without labels.
- **Instant search** that ignores accents; the keyboard *Go* key opens the first match.
- **Alphabetical favorites**: long-press an app in the panel to pin it; the list stays A–Z automatically, or in manual order (arrows in the *Apps* tab) if you prefer.
- **Fully customizable**: handle side, position, height, touch width and opacity, 22 preset colors and a **spectrum color picker** (with hex input).
- **Light, dark or system theme**, dynamic colors (Material You) and a layout that adapts to phones, tablets and landscape.
- **Hides in full screen**: the handle disappears in games and videos and comes back on its own (optional).
- **Work profile** support.
- **Starts automatically** after reboot.
- **Versioning built in**: the *About* screen shows the version history.
- **In-app updates**: on launch Sidekicker checks GitHub Releases; one tap downloads the APK, verifies SHA-256, package, version and signature, and opens the Android installer.

### 📥 Download

Grab the latest APK from **[Releases](https://github.com/Ald3b4r4n/Sidekicker/releases/latest)** and install it (allow "install unknown apps" for your browser or file manager). Every release ships the APK's `.sha256`.

### 🔐 Permissions and why

| Permission | Purpose |
|---|---|
| Display over other apps (`SYSTEM_ALERT_WINDOW`) | Draw the handle and panel over other apps (**required**) |
| Foreground service (`specialUse`) | Keep the handle available while you use your phone |
| Notifications | Show the service notification with *Open* and *Stop* actions |
| Run at startup | Re-enable the sidebar after a reboot |
| Ignore battery optimizations | Ask, through the system dialog, that the sidebar not be killed in the background |
| Internet | **Only** to check and download new versions from GitHub |
| Install unknown apps | Open the Android installer with the downloaded update (you always confirm) |

Apps are listed through `LauncherApps` + `<queries>` (launcher apps only), **without** `QUERY_ALL_PACKAGES`. Nothing leaves your device.

### 🚀 Usage

1. Open Sidekicker, tap **Allow** on *Display over other apps* and turn the switch on.
2. Swipe in from the right edge (default) to open the sidebar.
3. In **Apps**, star your favorites. They stay alphabetical; to sort them by hand, pick *Manual* under **Appearance → Favorites order** and use the arrows.
4. In **Appearance**, tune the handle and panel; the preview updates live.

> The "Sidekicker displayed over other apps" notice comes from Android itself. To hide it, long-press the notification and turn off that category.

> Tip: on Xiaomi, Samsung, Huawei and similar devices, set Sidekicker's battery usage to **unrestricted** so the system doesn't kill the service. On Xiaomi, also turn on **Autostart** (shortcut on the app's home screen).

### 🛠️ Build (terminal only, no Android Studio)

Requirements: **JDK 17+** and the **Android SDK** with platform 37 (`ANDROID_HOME` set). The Gradle Wrapper fetches the rest.

```bash
git clone https://github.com/Ald3b4r4n/Sidekicker.git
cd Sidekicker
./gradlew assembleDebug      # debug APK: app/build/outputs/apk/debug/
./gradlew assembleRelease    # release APK (signed when keystore.properties exists)
```

To sign releases, create a `keystore.properties` file at the root (git-ignored) with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`.

### 🏷️ Versioning and releases

Sidekicker follows **[Semantic Versioning](https://semver.org/)**, with a single source of truth in [`version.properties`](version.properties):

1. Bump `versionName` and increment `versionCode`.
2. Add the version section to [`CHANGELOG.md`](CHANGELOG.md) and `app/.../data/Changelog.kt`.
3. Commit, then run `.\scripts\release.ps1`. It builds the signed APK with Gradle, writes `dist/Sidekicker-vX.Y.Z.apk` + `.sha256`, tags `vX.Y.Z` and publishes the **GitHub Release** with the changelog notes.

### 👨‍💻 Developer

Built by **Antônio Rafael**, CEO of A&R Software Development and software engineer.

- 🌐 Website: **[antoniorafael.com.br](https://www.antoniorafael.com.br/)**
- 🏢 Company: **[AR Software Development](https://www.arsoftwaredevelopment.com.br/)** (software house for web systems, apps, automations and MVPs)

### 📄 License

[MIT](LICENSE) © 2026 Antônio Rafael
