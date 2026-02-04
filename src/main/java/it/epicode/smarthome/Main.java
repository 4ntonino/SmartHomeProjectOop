package it.epicode.smarthome;

import it.epicode.smarthome.composite.HomeComponent;
import it.epicode.smarthome.composite.RoomGroup;
import it.epicode.smarthome.concurrency.EnergyMonitor;
import it.epicode.smarthome.exception.DeviceException;
import it.epicode.smarthome.factory.DeviceFactory;
import it.epicode.smarthome.io.ConfigurazioneManager;
import it.epicode.smarthome.iterator.HomeComponentIterator;
import java.util.logging.Logger;

public class Main {
    
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        logger.info("=== Sistema SmartHome avviato ===");

        try {
            // --- 1. COMPOSITE: Struttura della casa ---
            // Ho scelto questo pattern per gestire stanze e dispositivi allo stesso modo (HomeComponent).
            // Mi permette di creare una gerarchia ad albero: Casa -> Stanze -> Dispositivi.
            RoomGroup myHouse = new RoomGroup("Villa Epicode");
            RoomGroup kitchen = new RoomGroup("Cucina");
            RoomGroup livingRoom = new RoomGroup("Salotto");
            RoomGroup bedroom = new RoomGroup("Camera");

            // --- 2. FACTORY: Creazione dispositivi ---
            // Uso la Factory per centralizzare la creazione. 
            // Vantaggio: se cambio come si costruisce una luce, lo modifico solo qui e non in tutto il main.
            HomeComponent light1 = DeviceFactory.createDevice("LIGHT", "Luce Principale", 100);
            HomeComponent light2 = DeviceFactory.createDevice("LIGHT", "Luce Cappa", 50);
            HomeComponent light3 = DeviceFactory.createDevice("LIGHT", "Luce Camera", 60);
            HomeComponent tv = DeviceFactory.createDevice("TV", "Smart TV Samsung", 200);
            HomeComponent thermostat = DeviceFactory.createDevice("THERMOSTAT", "Termostato", 1500);

            // Costruisco l'albero aggiungendo i dispositivi alle stanze...
            kitchen.add(light1);
            kitchen.add(light2);
            livingRoom.add(tv);
            livingRoom.add(thermostat); 
            bedroom.add(light3);

            // ...e le stanze alla casa principale.
            myHouse.add(kitchen);
            myHouse.add(livingRoom);
            myHouse.add(bedroom);

            // --- PERSISTENZA SU FILE ---
            // Simulo il salvataggio della configurazione (utile per ripristinare lo stato in futuro).
            System.out.println("\n--- SALVATAGGIO CONFIGURAZIONE SU FILE ---");
            ConfigurazioneManager configManager = new ConfigurazioneManager();
            configManager.salvaConfigurazione(myHouse);
            System.out.println("Configurazione salvata correttamente.");

            // --- 3. ITERATOR: Scorrere le stanze ---
            // Uso l'iterator per non esporre la lista interna (incapsulamento).
            // Chi usa questo codice non sa (e non deve sapere) che sotto c'è un ArrayList.
            System.out.println("\n--- USO DELL'ITERATOR PATTERN ---");
            System.out.println("Elenco stanze nella casa:");
            HomeComponentIterator iterator = myHouse.createIterator();
            while (iterator.hasNext()) {
                HomeComponent stanza = iterator.next();
                System.out.println("  - " + stanza.getName());
            }

            // --- 4. MULTITHREADING: Monitor consumi ---
            // Questo thread gira in background e controlla se superiamo la soglia (300W).
            // È fondamentale che sia un thread separato per non bloccare l'esecuzione principale.
            EnergyMonitor monitor = new EnergyMonitor(myHouse, 300);
            Thread monitorThread = new Thread(monitor);
            monitorThread.start();

            // --- INIZIO TEST FUNZIONALE ---
            
            System.out.println("\n--- STATO INIZIALE ---");
            myHouse.printStatus(""); // Metodo ricorsivo del Composite
            
            // Test 1: Accendo la cucina (Carico ok)
            System.out.println("\n--- ACCENSIONE CUCINA ---");
            kitchen.switchOn(); // Il comando si propaga a tutte le luci della cucina
            
            // Aspetto un attimo per dare tempo al monitor di leggere il valore
            Thread.sleep(4000);

            // Test 2: Accendo il salotto (Carico eccessivo -> Allarme)
            // TV (200W) + Termostato (1500W) + Cucina accesa = Sovraccarico
            System.out.println("\n--- ACCENSIONE SALOTTO (Provoca sovraccarico) ---");
            livingRoom.switchOn();

            Thread.sleep(4000); // Scatta l'allarme in console

            System.out.println("\n--- STATO ATTUALE ---");
            myHouse.printStatus("");

            // Spengo tutto in un colpo solo (vantaggio del Composite)
            System.out.println("\n--- SPEGNIMENTO GENERALE ---");
            myHouse.switchOff();

            // Chiudo il thread di monitoraggio 
            monitor.stop();
            monitorThread.join(); 
            
            System.out.println("\n=== Sistema arrestato correttamente ===");

        } catch (DeviceException e) {
            // Gestione errori 
            // Nascondo l'errore tecnico e mostro un messaggio leggibile.
            System.err.println(e.getMessaggioUtente());
            logger.severe("Dettaglio tecnico: " + e.getMessage());
        } catch (InterruptedException e) {
            logger.severe("Il thread principale è stato interrotto.");
        }
    }
}