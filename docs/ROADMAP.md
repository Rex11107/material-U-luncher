# Cosa resta da fare

Fatto nella v0.2: dock, sezioni personalizzabili (sposta app), app nascoste, impostazioni, scorciatoie al tocco lungo, pallini di notifica, gesto per le notifiche.

Ancora da fare, in ordine suggerito:

1. **Rinominare e riordinare le sezioni**, cartelle dentro le sezioni.
2. **Ordinamento per app più usate** (serve l'accesso ai dati di utilizzo, da concedere a mano).
3. **Ricerca nel cassetto** estesa a contatti e impostazioni.
4. **Backup/ripristino** delle scelte su file.
5. Release firmate con GitHub Actions.

## Esclusi per scelta

- **Doppio tocco per bloccare lo schermo** (e quindi nessun servizio di accessibilità).
- **Sveglia, timer, assistente IA, notizie**: le app di sistema fanno già questo.
- **Widget propri** (orologio, meteo, ecc.): il launcher non ne crea e non ne ospita, così non c'è sovrapposizione con i widget, gli "At a glance" e le impostazioni dello sfondo del Pixel. Se in futuro servisse una pagina widget, userebbe solo il selettore standard di Android e mai widget propri.
- **Scelta dello sfondo**: resta al sistema.

Nota: il gesto "scorri in giù" usa un'API non pubblica del sistema; se Android 16 la blocca, il gesto non fa nulla e va sostituito.

Regole fisse: open source (GPL-3.0), nessun riferimento a nomi o risorse di altri launcher, nessuna matrice di punti, nessun codice per produttore.
