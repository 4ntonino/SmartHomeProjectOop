## Smart Home Simulator - Progetto Object Oriented Programming


Benvenuto nel mio progetto finale per il corso di Object Oriented Programming. 
Questa applicazione Java simula un sistema di domotica centralizzato, permettendo la gestione gerarchica di stanze e dispositivi con un occhio di riguardo all'efficienza energetica.

## Obiettivo del Progetto
L'obiettivo è dimostrare l'applicazione pratica dei principi SOLID e dei principali Design Pattern studiati a lezione, simulando uno scenario reale: la gestione dei consumi in una casa intelligente.

## Architettura e Design Pattern
Per garantire un codice modulare, estensibile e manutenibile, ho implementato le seguenti soluzioni architetturali:

1. Composite Pattern (Struttura della casa)

Dove: HomeComponent (Interfaccia), RoomGroup, Dispositivi vari.

Motivazione: Ho scelto questo pattern per gestire la casa come una struttura ad albero. Mi permette di trattare sia una singola luce che un'intera stanza (o l'intera casa) allo stesso modo. Esempio: chiamando switchOn() sulla casa, il comando si propaga a cascata su tutte le stanze.

2. Factory Method (Creazione dispositivi)

Dove: DeviceFactory.java.

Motivazione: Per disaccoppiare la logica di creazione dall'utilizzo. Invece di istanziare oggetti con new SmartLight(...) nel main, uso la Factory. Questo rende il codice più pulito e facilita l'aggiunta futura di nuovi tipi di dispositivi.

3. Iterator Pattern (Attraversamento)

Dove: HomeComponentIterator.java.

Motivazione: Per rispettare l'incapsulamento. Questo pattern mi permette di scorrere gli elementi della casa senza esporre all'esterno la struttura dati interna (in questo caso un ArrayList).

4. Exception Shielding & I/O

Dove: DeviceException, ConfigurazioneManager.

Motivazione: Ho implementato una gestione robusta degli errori per mascherare eccezioni di basso livello (come IOException) e presentare messaggi chiari all'utente. La configurazione persiste su file per simulare un sistema reale.

5. Multithreading (Monitoraggio)

Dove: EnergyMonitor.java.

Motivazione: Un thread separato (Daemon) controlla costantemente i consumi in background, simulando il comportamento asincrono di un vero contatore intelligente che scatta in caso di sovraccarico.

6. Diagramma delle Classi (Semplificato)

HomeComponent (interface)
              /        \
             /          \
        RoomGroup      SmartLight
        (Composite)    SmartTV
                       SmartThermostat
                       (Foglie)

RoomGroup usa --> HomeComponentIterator
                          |
                   implementa Iterator <HomeComponent>


## Stack Tecnologico
Linguaggio: Java SE (JDK 17+)

Strutture Dati: Java Collections Framework (List, ArrayList) con uso intensivo di Generics per la type-safety.

Testing: JUnit (per unit testing dei singoli componenti).

Logging: java.util.logging per tracciare il flusso di esecuzione.


## Struttura del Codice
Il progetto segue una struttura di package logica per separare le responsabilità:

src/main/java/it/epicode/smarthome/
├── composite/    -> Interfacce e classi per la struttura ad albero (Pattern Composite)
├── factory/      -> Logica di creazione oggetti (Pattern Factory)
├── iterator/     -> Scorrimento delle liste (Pattern Iterator)
├── model/        -> Implementazioni concrete (Luci, TV, Termostati)
├── concurrency/  -> Gestione Thread e monitoraggio consumi
├── io/           -> Gestione salvataggio/caricamento file
├── exception/    -> Eccezioni personalizzate
└── Main.java     -> Entry point dell'applicazione

## Come compilare ed eseguire
Per avviare il progetto da riga di comando, posizionarsi nella cartella radice del progetto:

javac -d bin src/main/java/it/epicode/smarthome/Main.java
# Oppure se sei su Linux/Mac per compilare tutto:
# javac -d bin $(find src/main -name "*.java")


## Esecuzione
java -cp bin it.epicode.smarthome.Main


## Esempio di output
=== Sistema SmartHome avviato ===
[INFO] Configurazione salvata correttamente su file.

--- STATO INIZIALE ---
🏠 GRUPPO: Villa Epicode (Carico: 0.0W)
   ├── 🏠 GRUPPO: Cucina
   │    ├── 💡 Luce Principale [OFF]
   │    └── 💡 Luce Cappa [OFF]
   └── 🏠 GRUPPO: Salotto
        ├── 📺 Smart TV [OFF]
        └── 🌡️ Termostato [OFF]

--- TEST ACCENSIONE ---
✅ Cucina accesa. Consumo attuale: 150.0W

--- TEST SOVRACCARICO ---
⚠️ ALLARME: Rilevato picco di consumo (1850.0W)!
   >> Il monitor energetico ha segnalato l'anomalia.



Studente: Antonino Augugliaro Corso: Object Oriented Programming (OOP) Anno Accademico: 2025/2026