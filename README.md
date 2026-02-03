# 🏠 Smart Home Simulator

> Progetto finale per il corso di **Object Oriented Programming**  
> Simulazione di un sistema di domotica centralizzato con gestione gerarchica di stanze e dispositivi

---

## 📋 Indice

- [Obiettivo](#-obiettivo)
- [Architettura e Design Pattern](#-architettura-e-design-pattern)
- [Stack Tecnologico](#-stack-tecnologico)
- [Struttura del Progetto](#-struttura-del-progetto)
- [Come Eseguire](#-come-eseguire)
- [Esempio di Output](#-esempio-di-output)
- [Autore](#-autore)

---

## 🎯 Obiettivo

Dimostrare l'applicazione pratica dei **principi SOLID** e dei principali **Design Pattern** studiati a lezione, simulando uno scenario reale: la gestione dei consumi energetici in una casa intelligente.

---

## 🏗️ Architettura e Design Pattern

### Composite Pattern
**Dove:** `HomeComponent` (Interfaccia), `RoomGroup`, Dispositivi vari

Gestisce la casa come una struttura ad albero, permettendo di trattare sia una singola luce che un'intera stanza allo stesso modo. Chiamando `switchOn()` sulla casa, il comando si propaga a cascata su tutte le stanze.

### Factory Method
**Dove:** `DeviceFactory.java`

Disaccoppia la logica di creazione dall'utilizzo. Invece di istanziare oggetti con `new SmartLight(...)` nel main, uso la Factory, rendendo il codice più pulito e facilitando l'aggiunta di nuovi dispositivi.

### Iterator Pattern
**Dove:** `HomeComponentIterator.java`

Permette di scorrere gli elementi della casa rispettando l'incapsulamento, senza esporre la struttura dati interna (`ArrayList`).

### Exception Shielding & I/O
**Dove:** `DeviceException`, `ConfigurazioneManager`

Gestione robusta degli errori per mascherare eccezioni di basso livello (come `IOException`) e presentare messaggi chiari all'utente. La configurazione persiste su file.

### Multithreading
**Dove:** `EnergyMonitor.java`

Un thread separato (Daemon) controlla costantemente i consumi in background, simulando un contatore intelligente che scatta in caso di sovraccarico.

---

## 🛠️ Stack Tecnologico

| Tecnologia | Utilizzo |
|------------|----------|
| Java SE (JDK 17+) | Linguaggio principale |
| Java Collections | `List`, `ArrayList` con Generics |
| JUnit | Unit testing dei componenti |
| java.util.logging | Tracciamento del flusso di esecuzione |

---

## 📁 Struttura del Progetto

```
src/main/java/it/epicode/smarthome/
├── composite/      # Interfacce e classi per la struttura ad albero (Pattern Composite)
├── factory/        # Logica di creazione oggetti (Pattern Factory)
├── iterator/       # Scorrimento delle liste (Pattern Iterator)
├── model/          # Implementazioni concrete (Luci, TV, Termostati)
├── concurrency/    # Gestione Thread e monitoraggio consumi
├── io/             # Gestione salvataggio/caricamento file
├── exception/      # Eccezioni personalizzate
└── Main.java       # Entry point dell'applicazione
```

### Diagramma delle Classi (Semplificato)

```
                    «interface»
                   HomeComponent
                        │
           ┌────────────┼────────────┐
           │            │            │
      RoomGroup    SmartLight    SmartTV
     (Composite)                SmartThermostat
           │                     (Foglie)
           │
           ▼
  HomeComponentIterator
   (implementa Iterator)
```

---

## 🚀 Come Eseguire

### Compilazione

```bash
# Da riga di comando (cartella radice del progetto)
javac -d bin src/main/java/it/epicode/smarthome/Main.java

# Oppure per compilare tutti i file (Linux/Mac)
javac -d bin $(find src/main -name "*.java")
```

### Esecuzione

```bash
java -cp bin it.epicode.smarthome.Main
```

---

## 💻 Esempio di Output

```
=== Sistema SmartHome avviato ===
[INFO] Configurazione salvata correttamente su file.

--- STATO INIZIALE ---
🏠 GRUPPO: Villa Epicode (Carico: 0.0W)
├── 🏠 GRUPPO: Cucina
│   ├── 💡 Luce Principale [OFF]
│   └── 💡 Luce Cappa [OFF]
└── 🏠 GRUPPO: Salotto
    ├── 📺 Smart TV [OFF]
    └── 🌡️ Termostato [OFF]

--- TEST ACCENSIONE ---
✅ Cucina accesa. Consumo attuale: 150.0W

--- TEST SOVRACCARICO ---
⚠️ ALLARME: Rilevato picco di consumo (1850.0W)!

Il monitor energetico ha segnalato l'anomalia.
```

---

## 👤 Autore

**Antonino Augugliaro**  
Corso: Object Oriented Programming (OOP)  
Anno Accademico: 2025/2026

---

