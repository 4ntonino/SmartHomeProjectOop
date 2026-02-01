package it.epicode.smarthome;

import it.epicode.smarthome.composite.HomeComponent;
import it.epicode.smarthome.composite.RoomGroup;
import it.epicode.smarthome.concurrency.EnergyMonitor;
import it.epicode.smarthome.exception.DeviceException;
import it.epicode.smarthome.factory.DeviceFactory;
import it.epicode.smarthome.io.ConfigurazioneManager;
import it.epicode.smarthome.iterator.HomeComponentIterator;
import java.util.logging.Logger;

/**
 * Classe principale dell'applicazione Smart Home.
 * 
 * Pattern utilizzati:
 * - Factory: DeviceFactory per creare i dispositivi
 * - Composite: RoomGroup contiene altri RoomGroup o dispositivi
 * - Iterator: HomeComponentIterator per attraversare i componenti
 * - Exception Shielding: DeviceException nasconde i dettagli tecnici
 * 
 * Tecnologie utilizzate:
 * - Collections: ArrayList in RoomGroup
 * - Generics: List<HomeComponent>
 * - Java I/O: ConfigurazioneManager per salvare/caricare file
 * - Logging: java.util.logging
 * - Multithreading: EnergyMonitor
 */
public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        logger.info("=== Sistema SmartHome avviato ===");

        try {
            // Creo la struttura della casa usando COMPOSITE PATTERN
            RoomGroup myHouse = new RoomGroup("Villa Epicode");
            RoomGroup kitchen = new RoomGroup("Cucina");
            RoomGroup livingRoom = new RoomGroup("Salotto");
            RoomGroup bedroom = new RoomGroup("Camera");

            // Creo i dispositivi usando FACTORY PATTERN
            HomeComponent light1 = DeviceFactory.createDevice("LIGHT", "Luce Principale", 100);
            HomeComponent light2 = DeviceFactory.createDevice("LIGHT", "Luce Cappa", 50);
            HomeComponent light3 = DeviceFactory.createDevice("LIGHT", "Luce Camera", 60);
            HomeComponent tv = DeviceFactory.createDevice("TV", "Smart TV Samsung", 200);
            HomeComponent thermostat = DeviceFactory.createDevice("THERMOSTAT", "Termostato", 1500);

            // Aggiungo i dispositivi alle stanze (COMPOSITE)
            kitchen.add(light1);
            kitchen.add(light2);
            livingRoom.add(tv);
            livingRoom.add(thermostat);
            bedroom.add(light3);

            // Aggiungo le stanze alla casa (COMPOSITE)
            myHouse.add(kitchen);
            myHouse.add(livingRoom);
            myHouse.add(bedroom);

            // ===== DIMOSTRAZIONE JAVA I/O =====
            System.out.println("\n--- SALVATAGGIO CONFIGURAZIONE SU FILE ---");
            ConfigurazioneManager configManager = new ConfigurazioneManager();
            configManager.salvaConfigurazione(myHouse);
            System.out.println("Configurazione salvata!");

            // ===== DIMOSTRAZIONE ITERATOR PATTERN =====
            System.out.println("\n--- USO DELL'ITERATOR PATTERN ---");
            System.out.println("Elenco stanze nella casa:");
            HomeComponentIterator iterator = myHouse.createIterator();
            while (iterator.hasNext()) {
                HomeComponent stanza = iterator.next();
                System.out.println("  - " + stanza.getName());
            }

            // ===== AVVIO THREAD MONITORAGGIO =====
            EnergyMonitor monitor = new EnergyMonitor(myHouse, 300);
            Thread monitorThread = new Thread(monitor);
            monitorThread.start();

            // ===== DEMO FUNZIONAMENTO =====
            System.out.println("\n--- STATO INIZIALE ---");
            myHouse.printStatus("");
            System.out.println("Totale dispositivi: " + myHouse.contaDispositivi());

            System.out.println("\n--- ACCENSIONE CUCINA ---");
            kitchen.switchOn();
            
            Thread.sleep(4000);

            System.out.println("\n--- ACCENSIONE TV (Provoca sovraccarico) ---");
            livingRoom.switchOn();

            Thread.sleep(4000);

            System.out.println("\n--- STATO ATTUALE ---");
            myHouse.printStatus("");

            System.out.println("\n--- SPEGNIMENTO GENERALE ---");
            myHouse.switchOff();

            // Fermo il monitor
            monitor.stop();
            monitorThread.join();
            
            System.out.println("\n=== Sistema arrestato correttamente ===");

        } catch (DeviceException e) {
            // EXCEPTION SHIELDING: mostro solo il messaggio user-friendly
            System.err.println(e.getMessaggioUtente());
            logger.severe("Errore: " + e.getMessage());
        } catch (InterruptedException e) {
            logger.severe("Thread interrotto");
        }
    }
}
