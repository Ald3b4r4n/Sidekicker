# Changelog

Todas as mudanças relevantes do Sidekicker. Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e versões em [Semantic Versioning](https://semver.org/lang/pt-BR/).

*All notable changes to Sidekicker. Based on Keep a Changelog; versions follow Semantic Versioning.*

## [1.3.5] - 2026-12-15

### 🇧🇷 Correções
- **A sidebar tenta voltar sozinha depois de ser encerrada pelo sistema.** Alguns celulares matam o app e não o religam. Agora o Android verifica mais ou menos a cada 15 minutos, sem acordar o aparelho, e religa a sidebar se ela estiver ativada.
- **Memória devolvida mais cedo.** Depois que o painel fecha, ele e os ícones são descartados de verdade.

### 🇧🇷 Novidades
- **Atalho para o Início automático** na tela inicial, em aparelhos Xiaomi, Redmi e POCO.
- O arquivo de *Enviar log* mostra o uso de memória, inclusive a última medição antes de um encerramento, e deixa de fora as mensagens de rotina do sistema.

### 🇺🇸 Fixes
- **The sidebar tries to come back on its own after the system closes it.** Some phones kill the app and don't restart it. Android now checks roughly every 15 minutes, without waking the device, and restarts the sidebar if it is enabled.
- **Memory is given back sooner.** After the panel closes, it and its icons are actually discarded.

### 🇺🇸 What's new
- **Autostart shortcut** on the home screen, on Xiaomi, Redmi and POCO devices.
- The *Send log* file shows memory usage, including the last reading before a shutdown, and leaves out routine system messages.

## [1.3.4] - 2026-12-14

### 🇧🇷 Correções
- **A alça podia não voltar depois da tela cheia.** Em alguns celulares, o sistema não avisava que o jogo ou vídeo tinha saído da tela cheia, e a alça continuava escondida. Agora o app confere a cada 2 segundos enquanto ela está oculta, e abrir o Sidekicker também a traz de volta.
- O arquivo de *Enviar log* tem menos linhas repetidas do sistema e cobre um período maior.

### 🇺🇸 Fixes
- **The handle might not come back after full screen.** On some phones the system didn't report that a game or video had left full screen, so the handle stayed hidden. The app now checks every 2 seconds while it is hidden, and opening Sidekicker also brings it back.
- The *Send log* file has fewer repeated system lines and covers a longer period.

## [1.3.3] - 2026-12-14

### 🇧🇷 Correções
- **A sidebar não se desliga mais por uma falha momentânea.** Se a permissão de sobreposição parecer negada, o app confirma por 15 segundos antes de parar. Se o Android parar só o serviço da sidebar, o app tenta religá-lo.
- **A alça volta mesmo se o painel travar ao fechar.**
- Desligar a sidebar pela notificação agora sempre fica salvo.

### 🇧🇷 Novidades
- **Enviar log** na tela *Sobre*: gera um arquivo com os erros completos do app, os encerramentos e a atividade da sidebar. Nada é enviado sozinho; o arquivo só sai do celular se você compartilhar.
- **Atividade da sidebar** na tela *Sobre*: registra quando ela ligou, parou ou se escondeu em tela cheia, inclusive quando o app continua aberto e o Android não registra nenhum encerramento.

### 🇺🇸 Fixes
- **The sidebar no longer turns itself off over a momentary glitch.** If the overlay permission looks denied, the app keeps checking for 15 seconds before stopping. If Android stops only the sidebar service, the app tries to restart it.
- **The handle comes back even if the panel gets stuck while closing.**
- Turning the sidebar off from the notification is now always saved.

### 🇺🇸 What's new
- **Send log** on the *About* screen: creates a file with full app errors, shutdowns and sidebar activity. Nothing is sent automatically; the file only leaves your phone if you share it.
- **Sidebar activity** on the *About* screen: records when it started, stopped or hid in full screen, even when the app stays alive and Android reports no shutdown.

## [1.3.2] - 2026-12-14

### 🇧🇷 Melhorias
- **Menos memória em segundo plano.** Os ícones dos apps saem da memória 30 segundos depois que o painel fecha, ou antes, se o Android pedir. Isso pode diminuir a chance de o sistema encerrar o Sidekicker quando falta memória.
- **Últimos encerramentos mais claros.** Atualizações aparecem como "Atualização do app", e a lista mostra até 10 itens em vez de 3.

### 🇺🇸 Improvements
- **Less memory in the background.** App icons leave memory 30 seconds after the panel closes, or sooner if Android asks. This may lower the chance of the system closing Sidekicker when memory runs out.
- **Clearer recent shutdowns.** Updates are listed as "App update", and the list shows up to 10 entries instead of 3.

## [1.3.1] - 2026-12-14

### 🇧🇷 Correções
- **A sidebar não voltava depois de ser encerrada pelo sistema.** Quando o Android fechava o Sidekicker em segundo plano e o religava, o app lia as configurações antes de elas carregarem, entendia que a sidebar estava desligada e se encerrava. Agora ele espera as configurações reais.

### 🇧🇷 Novidades
- **Últimos encerramentos** na tela *Sobre* (Android 11 ou superior): mostra quando e por que o Android fechou o app. A informação fica só no celular.

### 🇺🇸 Fixes
- **The sidebar didn't come back after being closed by the system.** When Android closed Sidekicker in the background and restarted it, the app read its settings before they had loaded, assumed the sidebar was off and shut itself down. It now waits for the real settings.

### 🇺🇸 What's new
- **Recent shutdowns** on the *About* screen (Android 11 or later): shows when and why Android closed the app. This stays on your phone.

## [1.3.0] - 2026-12-14

### 🇧🇷 Novidades
- **A alça some em tela cheia.** Quando um jogo, vídeo ou outro app esconde a barra de status, a alça desaparece e deixa de receber toques; ao sair da tela cheia, ela volta sozinha. Já vem ligado e pode ser desligado em Aparência → Ocultar em tela cheia. Não exige nenhuma permissão nova.
- **Atualização que não para no meio.** O download da nova versão agora é feito pelo Android, com progresso na barra de notificações: você pode trocar de tela ou de app. Se o Sidekicker for fechado, ele retoma o acompanhamento ao abrir.
- **Nova seção do desenvolvedor** na tela *Sobre*, com foto, áreas de atuação e links para site, empresa, GitHub e LinkedIn.

### 🇺🇸 What's new
- **The handle hides in full screen.** When a game, video or other app hides the status bar, the handle disappears and stops receiving touches; it comes back on its own when you leave full screen. On by default, and can be turned off under Appearance → Hide in full screen. No new permission required.
- **Updates that don't stop halfway.** New versions are now downloaded by Android itself, with progress in the notification bar, so you can switch screens or apps. If Sidekicker is closed, it picks the download back up when reopened.
- **New developer section** on the *About* screen, with photo, areas of work and links to website, company, GitHub and LinkedIn.

## [1.2.2] - 2026-12-04

### 🇧🇷 Melhorias
- **Novo ícone "Quick Panel"**, escolhido entre as opções criadas no Canva: um celular com o painel lateral roxo e azul deslizando por cima, em fundo azul-marinho. Vale para o ícone do app, o ícone temático (Android 13+), a notificação e a marca dentro do app.

### 🇺🇸 Improvements
- **New "Quick Panel" icon**, picked from the options made in Canva: a phone with the purple-to-blue side panel sliding over it, on a navy background. Used for the app icon, themed icon (Android 13+), notification and in-app brand mark.

## [1.2.1] - 2026-12-04

### 🇧🇷 Correções
- **A vibração ao abrir a sidebar não funcionava em alguns aparelhos (ex.: Xiaomi/Poco com HyperOS).** Antes o app usava o "clique" pronto do sistema, que o Android trata como vibração de toque e alguns sistemas silenciam. Agora o app toca um pulso com duração e força próprias e, no Android 13+, marca a vibração como resposta física, que não depende da opção "vibração ao toque" do sistema.

### 🇧🇷 Novidades
- Força da vibração (Leve, Média ou Forte) em Aparência → Vibração ao tocar. Ao tocar numa opção, o celular vibra para você sentir.

### 🇺🇸 Fixes
- **Opening vibration didn't work on some devices (e.g. Xiaomi/Poco on HyperOS).** The app used the system's predefined "click", which Android treats as touch feedback and some systems mute. It now plays its own pulse with set duration and strength and, on Android 13+, tags it as hardware feedback, which doesn't depend on the system "touch vibration" option.

### 🇺🇸 What's new
- Vibration strength (Light, Medium or Strong) under Appearance → Vibration feedback. Tapping an option vibrates so you can feel it.

## [1.2.0] - 2026-12-04

### 🇧🇷 Novidades
- **Mais cores**: a paleta da alça e do painel passou de 6 para 22 cores prontas.
- **Seletor de cor por espectro**: escolha qualquer cor num quadro de saturação × brilho com barra de matiz, ou digite o código hexadecimal. Fica em Aparência → Cor de destaque, no botão colorido com "+".
- **Favoritos em ordem alfabética** (A–Z, ignorando acentos), por padrão. Quem preferir pode escolher "Manual" em Aparência → Ordem dos favoritos e reordenar com as setas em Apps.
- **Novo ícone**: painel lateral com uma grade de apps e a seta de abertura (o anterior lembrava um semáforo).

### 🇺🇸 What's new
- **More colors**: the handle/panel palette grew from 6 to 22 preset colors.
- **Spectrum color picker**: pick any color on a saturation × brightness square with a hue bar, or type a hex code. Under Appearance → Accent color, on the colorful "+" button.
- **Favorites sorted alphabetically** (A–Z, accent-insensitive) by default. Choose "Manual" under Appearance → Favorites order to reorder them with the arrows in Apps.
- **New icon**: a side panel with an app grid and an opening chevron (the old one looked like a traffic light).

## [1.1.1] - 2026-12-04

### 🇧🇷 Melhorias
- Vibração curta ao abrir a sidebar pela alça (deslizando ou tocando) e vibração mais forte ao segurar para arrastar a alça. Agora usa o vibrador direto, que funciona mesmo quando o sistema ignora a vibração de toque em janelas sobrepostas (ex.: HyperOS). Pode ser desligada em Aparência → Vibração ao tocar.

### 🇺🇸 Improvements
- Short vibration when opening the sidebar from the handle (swipe or tap) and a stronger one when long-pressing to drag the handle. It now uses the vibrator directly, which works even when the system ignores touch haptics in overlay windows (e.g. HyperOS). Can be turned off under Appearance → Vibration feedback.

## [1.1.0] - 2026-12-04

### 🇧🇷 Novidades
- **Atualização pelo próprio app**: ao abrir, o Sidekicker verifica se há versão nova; um toque baixa o APK, confere SHA-256, pacote, versão e assinatura, e abre o instalador do Android. Também disponível em Sobre → Verificar atualizações.

### 🇧🇷 Correções
- O aviso do Android "Sidekicker exibido sobre outros apps" não reaparece mais a cada abertura e fechamento da sidebar. A alça agora fica transparente e sem toque enquanto o painel está aberto, em vez de sair da tela.
- Dica na tela Início explicando como desativar esse aviso do sistema.

### 🇺🇸 What's new
- **In-app updates**: on launch Sidekicker checks for a new version; one tap downloads the APK, verifies SHA-256, package, version and signature, and opens the Android installer. Also under About → Check for updates.

### 🇺🇸 Fixes
- Android's "Sidekicker displayed over other apps" notice no longer pops up again on every sidebar open/close. The handle now turns transparent and untouchable while the panel is open instead of leaving the screen.
- Home screen tip explaining how to turn that system notice off.

## [1.0.1] - 2026-12-04

### 🇧🇷 Correções
- "Bateria sem restrições" agora abre o diálogo do sistema "Permitir execução sempre em segundo plano", que é o que o app verifica. Em aparelhos como OPPO/Realme/OnePlus (ColorOS), a chave "Permitir uso em segundo plano" do fabricante não ativava esse estado e o item continuava pedindo permissão.

### 🇺🇸 Fixes
- "Unrestricted battery" now opens the system "Allow app to always run in the background" dialog, which is what the app checks. On devices such as OPPO/Realme/OnePlus (ColorOS), the vendor's "Allow background usage" switch did not set that state, so the item kept asking for permission.

## [1.0.0] - 2026-12-04

### 🇧🇷 Novidades
- Lançamento inicial do Sidekicker
- Alça na borda da tela: deslize para dentro ou toque para abrir a sidebar
- Sidebar com abas **Favoritos** e **Todos**, mais busca instantânea (ignora acentos)
- Favoritos com ordem personalizada; toque e segure um app no painel para fixar ou ver informações
- Alça configurável: lado, posição, altura, largura de toque, opacidade e cor
- Toque e segure a alça e arraste para reposicioná-la
- Suporte a perfil de trabalho
- Tema claro/escuro/sistema, cores dinâmicas (Android 12+) e layout adaptado para tablets
- Religa sozinho após reiniciar o aparelho
- Verificação de novas versões pelo GitHub Releases (Sobre → Verificar atualizações)

### 🇺🇸 What's new
- Initial Sidekicker release
- Edge handle: swipe inward or tap to open the sidebar
- Sidebar with **Favorites** and **All** tabs plus instant, accent-insensitive search
- Favorites with custom order; long-press an app in the panel to pin it or open its info
- Configurable handle: side, position, height, touch width, opacity and color
- Long-press and drag the handle to move it
- Work profile support
- Light/dark/system theme, dynamic colors (Android 12+) and tablet-friendly layout
- Restarts automatically after reboot
- Update check through GitHub Releases (About → Check for updates)
