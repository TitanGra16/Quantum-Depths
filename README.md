# Quantum Depths

Quantum Depths è un gioco di ruolo testuale a turni ambientato in un dungeon. Il progetto include esplorazione, combattimenti, creazione del gruppo, inventario, missioni e salvataggio delle partite.

![Schermata di Quantum Depths](image.png)

## Stato del progetto

Progetto universitario recuperato da una sola copia disponibile. La cronologia originale non è disponibile: il repository non ricostruisce né simula i commit mancanti. Il codice è presentato nello stato in cui è stato recuperato e potrebbe richiedere interventi per essere eseguito su ambienti recenti.

## Requisiti

- Java 21 o successivo
- Maven

## Compilazione e test

I comandi vanno eseguiti dalla cartella del progetto Java:

```bash
cd dungeon-quest
mvn test
```

Per compilare senza eseguire i test:

```bash
mvn clean compile
```

## Avvio

Dalla cartella `dungeon-quest`:

```bash
mvn exec:java
```

Il progetto usa il plugin Maven Exec configurato per avviare `runner.Runner`. Le partite salvate vengono create nella cartella `dungeon-quest/data/`, che è esclusa da Git.

## Struttura

- `dungeon-quest/` — codice Java, risorse e test
- `class-diagram/` — diagramma delle classi in formato draw.io
- `image.png` — schermata del gioco

La relazione originale non è inclusa perché contiene dati di contatto e identificativi dei membri del gruppo. Potrà essere aggiunta in una copia ripulita e dopo aver concordato la pubblicazione con gli altri autori.

## Licenza

Al momento il repository non include una licenza. Prima di aggiungerne una o autorizzare il riutilizzo del codice, concorda la scelta con gli altri autori del progetto.
