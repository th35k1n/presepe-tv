# Presepe per Google TV

Scena animata del presepe in 16:9 che cambia ogni giorno, dall'8 dicembre al 6 gennaio, ogni anno.
Funziona senza rete: usa solo data e ora della TV.

## Ottenere l'APK

A ogni modifica caricata su GitHub parte da solo il flusso **Crea APK** (scheda **Actions**).
Quando finisce, il file `presepe.apk` è nella pagina **Releases** del repository.
Per rilanciarlo a mano: Actions > Crea APK > Run workflow.

### Caricare il progetto dal browser

1. Su GitHub crea un repository vuoto, per esempio `presepe-tv`.
2. Nella pagina del repository scegli **uploading an existing file**.
3. Trascina tutto il contenuto di questa cartella, compresa la cartella `.github`
   (su Mac è nascosta: si mostra con Cmd + Maiusc + punto).
4. Premi **Commit changes**.

## Installare sulla TV

### Con l'app Downloader (repository pubblico)

1. Sulla TV installa **Downloader by AFTVnews** dal Play Store.
2. Scrivi l'indirizzo `github.com/th35k1n/presepe-tv/releases/latest/download/presepe.apk`
3. Quando la TV blocca l'installazione, apri **Impostazioni** dall'avviso, autorizza Downloader e torna indietro.

### Con ADB dal PC (anche repository privato)

1. Sulla TV attiva le opzioni sviluppatore e il debug USB o wireless.
2. Dal PC: `adb connect INDIRIZZO-TV:5555`, poi `adb install -r presepe.apk`
   (con il debug wireless la porta è quella mostrata dalla TV).

## Telecomando

| Tasto | Effetto |
|---|---|
| Destra, sinistra | giorno successivo o precedente |
| Su, giù | cambia inquadratura |
| OK | accende o spegne la musica |
| Indietro | chiude l'app |

Dopo 90 secondi senza premere tasti, il presepe torna da solo alla data e all'ora reali.

## Dettagli

- La chiave in `app/presepe.keystore` non è segreta: serve solo a installare gli aggiornamenti sopra la versione precedente. Non usarla per pubblicare sul Play Store.
- Se la TV fatica, l'app abbassa da sola la risoluzione e ricorda la scelta.
- La scena è in `app/src/main/assets/index.html`.

## Crediti

- Melodie di pubblico dominio: Tu scendi dalle stelle, Stille Nacht, Adeste fideles. Arrangiamenti originali, suonati con il banco di suoni GeneralUser GS di S. Christian Collins.
- Caratteri Alegreya e Alegreya Sans, licenza SIL Open Font License 1.1 (testo in `app/src/main/assets/fonts`).
