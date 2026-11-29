# Material U Launcher

Launcher Android open source in stile Material You: cassetto delle app diviso in sezioni per categoria, icone e colori che seguono lo sfondo del telefono.

*English below.*

## Stato (v0.2)

- **Home**: sfondo del telefono visibile (lo sfondo si sceglie dalle impostazioni di sistema, non dal launcher); **dock** con fino a 5 app; scorri in alto per il cassetto, in giù per le notifiche, pressione lunga per le impostazioni del launcher.
- **Cassetto a sezioni**: Comunicazione, Internet, Multimedia, Intrattenimento, Giochi, Istruzione, Finanze e banche, Strumenti, Varie, Lavoro (altri profili). Ricerca, chip per saltare da una sezione all'altra.
- **Menu sulle app** (pressione lunga): scorciatoie dell'app, info, dock, **sposta in un'altra sezione**, nascondi, disinstalla.
- **Pallini di notifica** sulle icone (si attivano concedendo l'accesso alle notifiche).
- **Impostazioni**: icone a tema sì/no, colonne, gesto notifiche, app nascoste, azzera sezioni.
- **Material You**: colori letti dai colori di sistema, che Android ricava dallo sfondo; icone a tema con la forma di sistema.
- **Nessuno stile a matrice di punti**, nessun codice per produttore, nessuna libreria esterna, nessun permesso di rete.

Telefono di riferimento: Pixel 10a (Android 16). Richiede Android 16 (`minSdk 36`).

## Cosa NON fa, per scelta

Niente doppio tocco per bloccare, sveglia, assistente IA, notizie, widget propri e scelta dello sfondo: restano al sistema, così non c'è conflitto con le impostazioni e i widget del Pixel.

## Compilazione

Java Android senza librerie esterne. `./gradlew assembleDebug` (JDK 17, Android SDK 36). Ogni push compila l'APK con GitHub Actions (artefatto `MaterialULauncher-debug`).

## Documenti

- [Studio di Dot Launcher](docs/STUDIO_DOT_LAUNCHER.md) – cosa si riprende e cosa no (fase 1).
- [Parti specifiche per Honor](docs/HONOR_SPECIFICO.md) – cosa è stato lasciato fuori (fase 1.2).
- [Cosa manca](docs/ROADMAP.md) – fase 3.

## Licenza

[GNU GPL v3](LICENSE). Codice scritto da zero per questo progetto; nessun codice, nome o risorsa di altri launcher.

---

## English

Open-source Material You launcher: an app drawer split into category sections, with icons and colors that follow the wallpaper (system dynamic colors, themed icons). No dot-matrix styling, no vendor-specific code, no third-party libraries. Targets Pixel 10a / Android 16. License: GPL-3.0.
