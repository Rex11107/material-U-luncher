# Cosa manca (fase 3, da costruire dopo la base)

Ordine suggerito:

1. **Dock e preferiti** sulla home (quattro app, riordinabili) e pagina home con widget di sistema.
2. **Sezioni personalizzabili**: rinominare, riordinare, spostare app tra sezioni, cartelle (idea ripresa dallo studio di Dot Launcher, salvataggio JSON in `SharedPreferences`).
3. **Impostazioni** Material You: colonne della griglia, interruttore icone a tema, ordine alfabetico/più usate, app nascoste.
4. **Gesti**: doppio tocco per bloccare lo schermo, scorrimento giù per le notifiche (`EXPAND_STATUS_BAR` già dichiarato).
5. **Pallini di notifica** (`NotificationListenerService`), scorciatoie al tocco lungo (`LauncherApps.getShortcuts`).
6. **Ricerca universale** (app, contatti, impostazioni) e **tema di icone** di terze parti con licenza libera.
7. Release firmate con GitHub Actions (segreti per la chiave di firma).

Regole fisse: open source (GPL-3.0), nessun riferimento a nomi o risorse di altri launcher, nessuna matrice di punti, nessun codice per produttore.
