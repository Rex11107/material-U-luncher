# Material U Launcher

Launcher Android open source in stile Material You: cassetto delle app diviso in sezioni per categoria, icone e colori che seguono lo sfondo del telefono.

*English below.*

## Stato (v0.6)

Material U Launcher è il **launcher predefinito**. La Home mostra lo sfondo di sistema e i widget che scegli con la pressione lunga sullo sfondo (per toglierne uno, tienilo premuto). Scorri verso l'alto per aprire il cassetto; Home o indietro lo chiudono. Per tornare al launcher Pixel: Impostazioni → App → App predefinite → App Home.

- **Cassetto a sezioni**: Comunicazione, Internet, Multimedia, Intrattenimento, Giochi, Istruzione, Finanze e banche, Strumenti, Varie, Lavoro (altri profili). Chip per saltare da una sezione all'altra.
- **Sezioni tue**: tieni premuta un'intestazione per rinominarla o spostarla su/giù; sposta le app tra sezioni e raggruppale in cartelle.
- **Ordine**: A–Z oppure più usate (le conta l'app, nessun permesso).
- **Ricerca**: app, pagine delle impostazioni di sistema e, se lo attivi, contatti. L'icona a fianco apre le impostazioni dell'app.
- **Menu sulle app** (pressione lunga): info, sezione, cartella, nascondi, disinstalla.
- **Pallini di notifica** (concedendo l'accesso alle notifiche) e **icone a tema** Material You.
- **Backup** delle impostazioni su file e ripristino.
- **Release firmate** con GitHub Actions ([come attivarle](docs/RELEASE.md)).
- Nessuna matrice di punti, nessun codice per produttore, nessuna libreria esterna, nessun permesso di rete.

## Cosa NON fa, per scelta

Niente icone o pulsanti sulla Home (solo i widget); niente gesto per le notifiche; niente sveglia, assistente IA, notizie o scelta dello sfondo, che restano al sistema. La Home del Pixel (widget e icone) non è recuperabile da questo launcher.

## Compilazione

Java Android senza librerie esterne. `./gradlew assembleDebug` (JDK 17, Android SDK 36). Ogni push compila l'APK con GitHub Actions (artefatto `MaterialULauncher-debug`).

## Documenti

- [Studio di Dot Launcher](docs/STUDIO_DOT_LAUNCHER.md) – cosa si riprende e cosa no (fase 1).
- [Parti specifiche per Honor](docs/HONOR_SPECIFICO.md) – cosa è stato lasciato fuori (fase 1.2).
- [Release firmate](docs/RELEASE.md) e [cosa resta](docs/ROADMAP.md).

## Licenza

[GNU GPL v3](LICENSE). Codice scritto da zero per questo progetto; nessun codice, nome o risorsa di altri launcher.

---

## English

Open-source Material You launcher: an app drawer split into category sections, with icons and colors that follow the wallpaper (system dynamic colors, themed icons). No dot-matrix styling, no vendor-specific code, no third-party libraries. Targets Pixel 10a / Android 16. License: GPL-3.0.
