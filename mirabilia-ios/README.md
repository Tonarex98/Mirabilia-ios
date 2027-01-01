# Mirabilia 5e per iPhone e iPad

## Creare l'IPA
1. Estrai lo zip sul PC.
2. Con GitHub Desktop: File > Add local repository > scegli la cartella `mirabilia-ios` > "create a repository" > Publish repository, lasciando attivo **Keep this code private**.
3. Su github.com apri il repository > Actions > "Crea IPA". La compilazione parte da sola.
4. A fine build scarica l'artefatto `Mirabilia-ipa` ed estrai `Mirabilia.ipa`.

Se la build fallisce, scarica `log-errori` e mandami il file `build.log`.
(Se fallisce prima della compilazione, copia il testo del passaggio in rosso.)

## Installare
Apri `Mirabilia.ipa` con Sideloadly (PC) oppure con SideStore (sul dispositivo).
Con Apple ID gratuito va rinnovata ogni 7 giorni. Rinnova con lo stesso Apple ID e **non eliminare l'app**, altrimenti perdi i dati.

## Portare i personaggi da Android
Nell'app Android: Settings > Export backup. Sposta il file sull'iPhone (File / iCloud Drive) e poi: Settings > Import backup.

## Differenze rispetto ad Android
- Non c'è il tasto o gesto Indietro: si usa la freccia in alto.
- Backup automatico: una copia al giorno nella cartella dell'app (ultime 10), senza scelta di file o cartella esterni.
- Per salvare fuori dall'app: Settings > Export backup.
