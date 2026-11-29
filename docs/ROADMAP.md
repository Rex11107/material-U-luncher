# Cosa resta da fare

Fatto nella v0.2: dock, sezioni personalizzabili (sposta app), app nascoste, impostazioni, scorciatoie al tocco lungo, pallini di notifica, gesto per le notifiche.

Ancora da fare, in ordine suggerito:

1. **Doppio tocco per bloccare lo schermo** (richiede un servizio di accessibilità: va deciso se accettarlo).
2. **Rinominare e riordinare le sezioni**, cartelle dentro le sezioni.
3. **Pagina Home con widget di sistema** (`AppWidgetHost`).
4. **Ordinamento per app più usate** (serve l'accesso ai dati di utilizzo, da concedere a mano).
5. **Ricerca universale** (contatti, impostazioni, calcolatrice).
6. **Backup/ripristino** delle scelte su file.
7. Release firmate con GitHub Actions.

Nota: il gesto "scorri in giù" usa un'API non pubblica del sistema; se Android 16 la blocca, il gesto non fa nulla e va sostituito.

Regole fisse: open source (GPL-3.0), nessun riferimento a nomi o risorse di altri launcher, nessuna matrice di punti, nessun codice per produttore.
