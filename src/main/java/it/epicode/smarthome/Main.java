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
 * Classe principale che fa da "telecomando" di tutta la casa.
 * 
 * Qui metto insieme tutti i pattern che ho studiato:
 * - COMPOSITE: per costruire la gerarchia casa -> stanze -> dispositivi
 * - FACTORY: per creare i dispositivi senza usare "new" direttamente
 * - ITERATOR: per scorrere le stanze senza esporre l'ArrayList interno
 * - MULTITHREADING: un thread daemon che controlla i consumi in background
 * - EXCEPTION SHIELDING: catturo le eccezioni tecniche e mostro messaggi "umani"
 */
public class Main {
    
    // Logger per tracciare cosa succede (utile per debug)
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        logger.info("=== Sistema SmartHome avviato ===");

        try {
            /*
             * COMPOSITE PATTERN - Costruisco la struttura della casa
             * 
             * L'idea è trattare tutto come un "HomeComponent": sia una singola lampadina
             * che un'intera stanza. Così quando chiamo switchOn() sulla casa,
             * il comando "scende" automaticamente a tutte le stanze e dispositivi.
             * 
             * È come una matrioska: la casa contiene stanze, le stanze contengono dispositivi.
             */
            RoomGroup myHouse = new RoomGroup("Villa Epicode");
            RoomGroup kitchen = new RoomGroup("Cucina");
            RoomGroup livingRoom = new RoomGroup("Salotto");
            RoomGroup bedroom = new RoomGroup("Camera");

            /*
             * FACTORY PATTERN - Creo i dispositivi
             * 
             * Invece di scrivere: new SmartLight("Luce", 100)
             * uso: DeviceFactory.createDevice("LIGHT", "Luce", 100)
             * 
             * Perché? Se domani voglio aggiungere un nuovo tipo di dispositivo,
             * modifico SOLO la Factory, non devo toccare il Main.
             * Inoltre il Main non deve sapere che classi concrete esistono.
             */
            HomeComponent light1 = DeviceFactory.createDevice("LIGHT", "Luce Principale", 100);
            HomeComponent light2 = DeviceFactory.createDevice("LIGHT", "Luce Cappa", 50);
            HomeComponent light3 = DeviceFactory.createDevice("LIGHT", "Luce Camera", 60);
            HomeComponent tv = DeviceFactory.createDevice("TV", "Smart TV Samsung", 200);
            HomeComponent thermostat = DeviceFactory.createDevice("THERMOSTAT", "Termostato", 1500);

            // Monto la struttura: dispositivi dentro le stanze...
            kitchen.add(light1);
            kitchen.add(light2);
            livingRoom.add(tv);
            livingRoom.add(thermostat);  // il termostato consuma 1500W, servirà per testare il sovraccarico
            bedroom.add(light3);

            // ...e stanze dentro la casa
            myHouse.add(kitchen);
            myHouse.add(livingRoom);
            myHouse.add(bedroom);

            /*
             * JAVA I/O - Salvo la configurazione su file
             * 
             * ConfigurazioneManager usa FileWriter/BufferedWriter per scrivere
             * lo stato della casa su un file .txt. Così simulo un sistema reale
             * che deve "ricordare" come era configurato.
             */
            System.out.println("\n--- SALVATAGGIO CONFIGURAZIONE SU FILE ---");
            ConfigurazioneManager configManager = new ConfigurazioneManager();
            configManager.salvaConfigurazione(myHouse);
            System.out.println("Configurazione salvata!");

            /*
             * ITERATOR PATTERN - Scorro le stanze senza esporre l'implementazione
             * 
             * RoomGroup internamente usa un ArrayList, ma chi usa l'iterator
             * non lo sa e non gli interessa. Se domani cambio struttura dati,
             * il codice qui sotto continua a funzionare uguale.
             */
            System.out.println("\n--- USO DELL'ITERATOR PATTERN ---");
            System.out.println("Elenco stanze nella casa:");
            HomeComponentIterator iterator = myHouse.createIterator();
            while (iterator.hasNext()) {
                HomeComponent stanza = iterator.next();
                System.out.println("  - " + stanza.getName());
            }

            /*
             * MULTITHREADING - Avvio il monitor energetico
             * 
             * EnergyMonitor gira su un thread separato e controlla ogni tot millisecondi
             * se il consumo totale supera la soglia (300W in questo caso).
             * È un thread daemon, quindi muore quando il programma principale finisce.
             */
            EnergyMonitor monitor = new EnergyMonitor(myHouse, 300);
            Thread monitorThread = new Thread(monitor);
            monitorThread.start();

            // Mostro lo stato iniziale (tutto spento, consumo 0W)
            System.out.println("\n--- STATO INIZIALE ---");
            myHouse.printStatus("");
            System.out.println("Totale dispositivi: " + myHouse.contaDispositivi());

            // Accendo la cucina: 100W + 50W = 150W (sotto soglia, tutto ok)
            System.out.println("\n--- ACCENSIONE CUCINA ---");
            kitchen.switchOn();
            
            // Aspetto un po' per far lavorare il monitor
            Thread.sleep(4000);

            // Accendo il salotto: 200W + 1500W = 1700W totali -> ALLARME SOVRACCARICO!
            System.out.println("\n--- ACCENSIONE TV (Provoca sovraccarico) ---");
            livingRoom.switchOn();

            Thread.sleep(4000);

            System.out.println("\n--- STATO ATTUALE ---");
            myHouse.printStatus("");

            // Spengo tutto con UNA sola chiamata (grazie al Composite!)
            System.out.println("\n--- SPEGNIMENTO GENERALE ---");
            myHouse.switchOff();

            // Fermo il thread monitor in modo pulito
            monitor.stop();
            monitorThread.join();  // aspetto che il thread finisca
            
            System.out.println("\n=== Sistema arrestato correttamente ===");

        } catch (DeviceException e) {
            /*
             * EXCEPTION SHIELDING
             * 
             * DeviceException wrappa le eccezioni tecniche (IOException, ecc.)
             * e offre un messaggio "user-friendly" da mostrare all'utente.
             * I dettagli tecnici li loggo per il debug, ma l'utente vede solo
             * qualcosa tipo "Errore durante il salvataggio della configurazione".
             */
            System.err.println(e.getMessaggioUtente());
            logger.severe("Errore: " + e.getMessage());
        } catch (InterruptedException e) {
            // Thread.sleep() può essere interrotto, devo gestirlo
            logger.severe("Thread interrotto");
        }
    }
}