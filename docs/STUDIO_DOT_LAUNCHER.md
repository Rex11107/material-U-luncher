# Fase 1 – Studio di Dot Launcher (sola lettura)

Dot Launcher è un launcher Java Android senza librerie esterne (≈30.000 righe, minSdk 26, targetSdk 34),
con una sola `HomeActivity` di ≈8.000 righe che costruisce tutta l'interfaccia a codice.

## Cosa contiene e cosa serve a Material U Launcher

| Area | File principali | Riuso in Material U |
|---|---|---|
| Cassetto a sezioni | `Sections`, `AppSections`, `AppTile`, `Pager` | **Idea ripresa**: app divise per categoria, barra delle sezioni, sezioni "Tutte" e "Lavoro". Codice riscritto da zero. |
| Smistamento categorie | `Sections.categorize` (parole chiave su pacchetto/nome + `ApplicationInfo.category`) | **Idea ripresa**: `Categorizer`, con elenchi di parole propri e senza marchi di terzi. |
| Icone | `IconFactory`, `IconPacks`, `SectionIcons` | **Non ripreso**: sostituito dalle icone a tema Material You. |
| Stile a matrice di punti | `DotFont`, `DotTextView`, `DotTile`, `DotWave`, `Draw`, `Fonts` (Doto), `WallpaperGen` (scena "matrix"), `LiveScenes`, `SectionIcons` 9×9 | **Escluso** (richiesta 3). |
| Widget, pagina IA, notizie, sveglia, anello fotocamera, pannello volume | molti | **Esclusi** (scelta del proprietario: ci pensano il sistema e le app di sistema). |
| Ricerca universale, benessere digitale | `UniversalSearch`, `Usage` | Rimandati; vedi `docs/ROADMAP.md`. |
| Persistenza | JSON in `SharedPreferences` (`sections`) | Idea ripresa per l'ordine personalizzato delle sezioni. |
| Build | Gradle 8.9, AGP 8.5.2, GitHub Actions | Ripreso e semplificato. |

## Stile da NON portare (matrice di punti)

- Caratteri a punti: `DotFont.java` (font 5×7), `Doto.ttf`, `Fonts.dot`, `DotTextView`.
- Icone a griglia 9×9 / 11×11: `SectionIcons`, `Draw` (sprite a punti).
- Tile e widget a punti: `DotTile`, `DotWave`, `CameraRing` (stile puntini), `VolumePanel` (pillola a puntini).
- Sfondi: scena `matrix` in `WallpaperGen`, `LiveScenes` a puntini.
- Stringhe "Classico: puntini e caratteri a matrice", "Matrice", ecc. in `T.java`.

## Elementi legati ad altri launcher (da NON portare)

- `AndroidManifest.xml` → `<queries>` con le azioni tema di altri launcher (`org.adw.launcher.THEMES`, `com.novalauncher.THEME`,
  `com.gau.go.launcherex.theme`, `com.dlto.atom.launcher.THEME`, `com.teslacoilsw.launcher.THEME`) e `IconPacks`.
- Nomi e crediti di terzi in README/`T.java` (Fossify Clock, FakeDawn) legati alla sveglia, che non è nella base.
- Il nome "Dot" in package (`it.rex.dotlauncher`), etichette, authority del provider, canali, chiavi di backup.

Material U Launcher usa il package `org.materialu.launcher`, nome e risorse nuovi, nessun riferimento ad altri launcher.
