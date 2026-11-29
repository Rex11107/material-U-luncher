# Fase 1.2 – Cosa in Dot Launcher nasce dalle specifiche Honor (Magic5 Lite, MagicOS / Android 13)

Dot Launcher è stato costruito su un Honor. Questi punti sono **adattamenti a quel telefono** e non vanno portati
su un Pixel 10a (Android 16, Pixel UI), dove il comportamento di sistema è quello standard.

| # | Dove (dot-launcher) | Cosa risolveva su Honor | Su Pixel 10a | Decisione |
|---|---|---|---|---|
| 1 | `HomeActivity` ~r.1070 (`FLAG_LAYOUT_NO_LIMITS`), `res/values/themes.xml` (barre trasparenti "più affidabili su MagicOS") | MagicOS non lasciava disegnare sotto la barra di stato | Edge-to-edge standard | **Escluso**: si usa l'edge-to-edge standard di Android 15+ (`WindowInsets`) |
| 2 | `SwipeBackFrame`, `enableSwipeBack()`, usi in `AlarmsActivity`, `WallpaperActivity`, impostazioni | Honor tiene per sé il gesto "indietro" quando l'app è la home | Il gesto di sistema arriva alla home (predictive back) | **Escluso**: `OnBackInvokedCallback` standard |
| 3 | README e `HomeActivity` r.4963: "spegni il dock in Funzioni di accessibilità › Multi-finestra" | Sidebar/dock di MagicOS interferiva col trascinamento laterale | Non esiste | **Escluso** |
| 4 | `AlarmsActivity.openAutostart()` + README "Honor e Huawei: Avvio app › Gestisci manualmente" + stringa T "Honor/Huawei…" | Gestione batteria/avvio automatico aggressiva dei produttori (hihonor, huawei, miui, coloros, oplus, vivo, samsung) | Nessuna schermata OEM; basta l'esenzione batteria standard | **Escluso**: niente elenco di componenti di produttori |
| 5 | `DotAlarmService.startSound()` | Volume del lettore troppo basso su Honor, quindi si alzava il volume di sistema della sveglia | Non necessario | **Escluso** (e la sveglia non è nella base) |
| 6 | `ChargeClockActivity.hideBars()` "dopo setContentView… Android 13, Honor l'app si chiudeva" | Crash nascondendo le barre prima della finestra | `WindowInsetsController` standard | **Escluso** (funzione non nella base) |
| 7 | `WallpaperActivity.applyAnimated()` | Honor non anima lo sfondo animato sulla schermata di blocco: pulsanti separati home / blocco | Pixel li gestisce | **Escluso** (funzione non nella base) |
| 8 | `Usage.IGNORED` (`com.hihonor.android.launcher`, `com.huawei.android.launcher`) | Escludere i launcher Honor/Huawei dai tempi d'uso | Non servono | **Escluso** |
| 9 | `.github/ISSUE_TEMPLATE/bug.yml` placeholder "Honor Magic5 Lite, Android 13 (MagicOS)" | Esempio nel modulo segnalazioni | — | **Riscritto** con esempio Pixel |
| 10 | `build.gradle`: `minSdk 26`, `targetSdk 34`, `screenOrientation=nosensor` | Compatibilità con Android 13 e schermo fisso | Pixel 10a ha Android 16 | **Cambiato**: `minSdk 31` (colori dinamici), `targetSdk 35` |

## Conseguenza per Material U Launcher

- Nessun codice dipendente dal produttore: solo API Android standard (`LauncherApps`, `WindowInsets`, colori di sistema `system_*`).
- Obiettivo: Pixel 10a con Android 16. Altri Pixel/AOSP con Android 12+ dovrebbero funzionare allo stesso modo.
