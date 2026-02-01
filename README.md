# Smart Home - Progetto Finale

## Descrizione
Applicazione Java che simula il controllo di una casa domotica. Permette di gestire dispositivi smart (luci, TV, termostati) organizzati in stanze.

## Come funziona
- La casa è organizzata in **stanze** (Cucina, Salotto, ecc.)
- Ogni stanza contiene **dispositivi** (luci, TV, termostati)
- Si può accendere/spegnere una singola stanza o tutta la casa
- Un **monitor energetico** controlla il consumo e avvisa se si supera il limite

## Pattern utilizzati

### 1. Factory Pattern
**Dove**: `DeviceFactory.java`

**Perché**: Per creare i dispositivi in modo centralizzato. Invece di fare `new SmartLight(...)` ovunque, uso `DeviceFactory.createDevice("LIGHT", ...)`. Così la validazione è in un posto solo.

### 2. Composite Pattern
**Dove**: `HomeComponent` (interfaccia) + `RoomGroup` (composite) + dispositivi (foglie)

**Perché**: Una stanza può contenere dispositivi, ma anche la casa può contenere stanze. Quando chiamo `casa.switchOn()`, si accendono tutti i dispositivi di tutte le stanze automaticamente.

### 3. Iterator Pattern
**Dove**: `HomeComponentIterator.java`

**Perché**: Per attraversare i componenti di un gruppo senza esporre la lista interna. Uso `createIterator()` invece del for-each normale.

### 4. Exception Shielding
**Dove**: `DeviceException.java`

**Perché**: Se c'è un errore tecnico (es. IOException), non mostro lo stack trace all'utente. Mostro solo un messaggio comprensibile tipo "Errore nel salvataggio".

## Tecnologie utilizzate

| Tecnologia | Dove | Perché |
|------------|------|--------|
| Collections | `RoomGroup.java` | ArrayList per memorizzare i componenti |
| Generics | `List<HomeComponent>` | Per avere type-safety |
| Java I/O | `ConfigurazioneManager.java` | Per salvare/caricare la configurazione su file |
| Logging | `java.util.logging` | Per registrare eventi e errori |
| JUnit | `SmartHomeTest.java` | Per testare il codice |
| Multithreading | `EnergyMonitor.java` | Per monitorare il consumo in background |

## Struttura del progetto

```
src/
├── main/java/it/epicode/smarthome/
│   ├── Main.java                 # Punto di ingresso
│   ├── composite/
│   │   ├── HomeComponent.java    # Interfaccia base
│   │   └── RoomGroup.java        # Gruppo (stanza/casa)
│   ├── model/
│   │   ├── SmartLight.java       # Luce
│   │   ├── SmartTV.java          # TV
│   │   └── SmartThermostat.java  # Termostato
│   ├── factory/
│   │   └── DeviceFactory.java    # Crea i dispositivi
│   ├── iterator/
│   │   └── HomeComponentIterator.java  # Iterator
│   ├── exception/
│   │   └── DeviceException.java  # Eccezione personalizzata
│   ├── io/
│   │   └── ConfigurazioneManager.java  # Salva/carica file
│   └── concurrency/
│       └── EnergyMonitor.java    # Monitor energetico
└── test/java/it/epicode/smarthome/
    └── SmartHomeTest.java        # Test JUnit
```

## Diagramma UML (semplificato)

```
        HomeComponent (interface)
              /        \
             /          \
        RoomGroup      SmartLight
        (composite)    SmartTV
                       SmartThermostat
                       (foglie)
```

```
RoomGroup usa --> HomeComponentIterator
                          |
                   implementa Iterator<HomeComponent>
```

## Come compilare e eseguire

```bash
# Compila
javac -d out $(find src/main -name "*.java")

# Esegui
java -cp out it.epicode.smarthome.Main
```

## Esempio di output

```
=== Sistema SmartHome avviato ===

--- SALVATAGGIO CONFIGURAZIONE SU FILE ---
Configurazione salvata!

--- USO DELL'ITERATOR PATTERN ---
Elenco stanze nella casa:
  - Cucina
  - Salotto
  - Camera

--- STATO INIZIALE ---
🏠 GRUPPO: Villa Epicode (Carico: 0.0W)
   🏠 GRUPPO: Cucina (Carico: 0.0W)
      💡 Luce Principale [OFF] (100.0W)
      💡 Luce Cappa [OFF] (50.0W)
   🏠 GRUPPO: Salotto (Carico: 0.0W)
      📺 Smart TV Samsung [OFF] (200.0W)
      🌡️ Termostato [OFF] (1500.0W)
   🏠 GRUPPO: Camera (Carico: 0.0W)
      💡 Luce Camera [OFF] (60.0W)

--- ACCENSIONE CUCINA ---
✅ Consumo nella norma: 150.0W

--- ACCENSIONE TV (Provoca sovraccarico) ---
⚠️ ALLARME SOVRACCARICO! Consumo: 1850.0W (Max: 300.0W)
```

## Limitazioni
- Non c'è interfaccia grafica (solo riga di comando)
- Il caricamento da file non ricostruisce esattamente la struttura gerarchica
- Non si può programmare l'accensione a orari prestabiliti

## Possibili miglioramenti futuri
- Aggiungere interfaccia grafica con JavaFX
- Salvare anche lo stato on/off dei dispositivi
- Aggiungere pattern Observer per notifiche
- Collegamento con dispositivi reali via API

---
**Autore**: Antonino  
**Corso**: Epicode - Programmazione Java  
**Anno**: 2025/2026
