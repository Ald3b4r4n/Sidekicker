# Análise de referência (REA)

Antes de escrever o Sidekicker, dois apps de sidebar populares foram inspecionados **estaticamente** com o REA (Reverse Engineer Anything — JADX headless + leitura de manifest) para entender a *arquitetura* do gênero. Nenhum código, recurso ou imagem desses apps foi copiado: o Sidekicker é uma implementação própria, escrita do zero em Kotlin + Jetpack Compose.

> Os APKs de referência ficam apenas na máquina de desenvolvimento (`reference/`, ignorado pelo Git) e **não são redistribuídos**.

## Apps analisados

| | Panels – Sidebar launcher | Side Bar – Edge Screen |
|---|---|---|
| Pacote | `com.fossor.panels` 1.606 | `com.bhanu.sidebarfree` 2.24 |
| minSdk / targetSdk | 29 / 37 | 32 / 37 |
| Classes (DEX) | ~10.600 | ~2.300 |
| Overlay | `OverlayService` + `AppService` (FGS `specialUse`) | `BottomGestureService` (FGS `specialUse`) |
| Extras | Accessibility, NotificationListener, widgets, contatos, anúncios, billing | Notas, billing |

## Padrões confirmados

1. **Serviço em primeiro plano com tipo `specialUse`**: os dois mantêm a alça viva com um *foreground service*; no Android 14+ chamam `startForeground(id, notif, FOREGROUND_SERVICE_TYPE_SPECIAL_USE)` (valor `0x40000000` visto no bytecode).
2. **`SYSTEM_ALERT_WINDOW` + `WindowManager.addView`**: a alça é uma `View` comum adicionada como `TYPE_APPLICATION_OVERLAY`; a remoção tenta `removeView` e cai para `removeViewImmediate` em caso de erro.
3. **Detecção de gesto na própria alça**: `GestureDetector` (`onFling`/`onScroll`/`onLongPress`) na view da borda decide quando abrir o painel.
4. **`RECEIVE_BOOT_COMPLETED`** para religar após reiniciar o aparelho.
5. **`QUERY_ALL_PACKAGES`** nos dois, para listar apps.

## Decisões do Sidekicker a partir disso

| Tema | Referências | Sidekicker |
|---|---|---|
| Listar apps | `QUERY_ALL_PACKAGES` | `<queries>` com `MAIN/LAUNCHER` + `LauncherApps` (menos permissão, inclui perfil de trabalho) |
| Gesto | `GestureDetector` | `onTouchEvent` próprio: deslizar para dentro, toque, e toque longo + arrastar para reposicionar |
| UI do painel | Views XML | Jetpack Compose em janela de overlay (`OverlayOwner` fornece Lifecycle/SavedState) |
| Fechar painel | — | botão/gesto voltar (`OnBackInvokedCallback` no Android 13+) e perda de foco (Home, notificações) |
| Monetização | anúncios + billing + licenciamento | nenhuma: sem anúncios, sem rastreamento, sem permissão de internet além da checagem de versão |
| Acessibilidade | Panels usa AccessibilityService | não usado (evita permissão sensível) |
