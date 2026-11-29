# Material U Launcher

Launcher Android open source in stile Material You: cassetto delle app diviso in sezioni per categoria, icone e colori che seguono lo sfondo del telefono.

*English below.*

## Stato: base (v0.1)

- **Home**: sfondo del telefono visibile; scorri in alto o tocca il pulsante per aprire il cassetto; pressione lunga per cambiare sfondo.
- **Cassetto a sezioni**: Comunicazione, Internet, Multimedia, Intrattenimento, Giochi, Istruzione, Finanze e banche, Strumenti, Varie, Lavoro (profili aggiuntivi). Ricerca, chip per saltare da una sezione all'altra, elenco continuo.
- **Material You**: colori letti dai colori di sistema (`system_accent*`, `system_neutral*`), che Android ricava dallo sfondo; icone a tema (livello monocromatico, Android 13+) con la forma di sistema.
- **Nessuno stile a matrice di punti**: caratteri e icone standard del sistema.
- Solo API standard di Android: nessun codice per produttore, nessuna libreria esterna, nessun permesso di rete.

Telefono di riferimento: Pixel 10a (Android 16). Richiede Android 12 o successivo (`minSdk 31`).

## Compilazione

Java Android senza librerie esterne. `./gradlew assembleDebug` (JDK 17, Android SDK 35). Ogni push compila l'APK con GitHub Actions (artefatto `MaterialULauncher-debug`).

## Documenti

- [Studio di Dot Launcher](docs/STUDIO_DOT_LAUNCHER.md) – cosa si riprende e cosa no (fase 1).
- [Parti specifiche per Honor](docs/HONOR_SPECIFICO.md) – cosa è stato lasciato fuori (fase 1.2).
- [Cosa manca](docs/ROADMAP.md) – fase 3.

## Licenza

[GNU GPL v3](LICENSE). Codice scritto da zero per questo progetto; nessun codice, nome o risorsa di altri launcher.

---

## English

Open-source Material You launcher: an app drawer split into category sections, with icons and colors that follow the wallpaper (system dynamic colors, themed icons). No dot-matrix styling, no vendor-specific code, no third-party libraries. Targets Pixel 10a / Android 12+. License: GPL-3.0.
