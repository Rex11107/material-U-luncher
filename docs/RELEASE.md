# Release firmate

Le release si pubblicano da sole a ogni push su `main`, ma solo se nel repository ci sono i segreti della chiave di firma.
Senza segreti la build di prova (APK debug) funziona lo stesso e la release viene saltata.

## Una volta sola: creare la chiave

Sul tuo computer (serve Java). **Conserva il file `.jks` e la password: se li perdi non potrai più aggiornare l'app installata.**

```
keytool -genkeypair -v -keystore materialu.jks -alias materialu -keyalg RSA -keysize 4096 -validity 36500
base64 -w0 materialu.jks > materialu.jks.b64     # su Mac: base64 -i materialu.jks | tr -d '\n'
```

## Segreti da inserire

GitHub › repository › Settings › Secrets and variables › Actions › New repository secret:

| Segreto | Valore |
|---|---|
| `KEYSTORE_B64` | contenuto di `materialu.jks.b64` |
| `KEYSTORE_PASSWORD` | la password scelta (vale sia per il file sia per la chiave) |
| `KEY_ALIAS` | `materialu` |

Non salvare mai il file `.jks` nel repository (è già in `.gitignore`).

## Dopo

Ogni push su `main` crea la release `v0.3.N` con `MaterialULauncher.apk`. Gli aggiornamenti si installano sopra la versione precedente solo se la chiave è sempre la stessa.
