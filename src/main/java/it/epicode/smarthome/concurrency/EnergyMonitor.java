package it.epicode.smarthome.concurrency;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.logging.Logger;

/**
 * Gestisce il monitoraggio dei consumi su un binario parallelo (Thread).
 * * Ho implementato Runnable perché voglio simulare un contatore reale:
 * deve controllare costantemente i watt SENZA bloccare il resto del programma.
 * Se facessi questo controllo nel Main, l'applicazione si congelerebbe.
 */
public class EnergyMonitor implements Runnable {
    private static final Logger logger = Logger.getLogger(EnergyMonitor.class.getName());
    
    private HomeComponent wholeHouse;
    private double maxWatt;
    
    // Flag volatile (o comunque condiviso) per fermare il ciclo while in modo pulito
    private boolean running = true;

    public EnergyMonitor(HomeComponent house, double maxWatt) {
        this.wholeHouse = house;
        this.maxWatt = maxWatt;
    }

    /**
     * Serve a spegnere il monitor "gentilmente".
     * Setto il flag a false così al prossimo giro il while termina.
     */
    public void stop() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            // Ciclo di vita del thread: continua finché non gli dico di smettere.
            while (running) {
                
                // Qui sfrutto la potenza del Composite:
                // Chiedo i consumi alla radice (la Casa) e ottengo la somma totale
                // senza dover sapere quante stanze o luci ci sono.
                double currentLoad = wholeHouse.getPowerConsumption();
                
                // Logica di controllo (Simulazione salvavita)
                if (currentLoad > maxWatt) {
                    logger.warning("⚠️ ALLARME SOVRACCARICO! Consumo: " + currentLoad + "W (Max: " + maxWatt + "W)");
                } else {
                    // Loggo info per far vedere che il sistema è "vivo"
                    logger.info("✅ Consumo nella norma: " + currentLoad + "W");
                }

                // Metto il thread in pausa per 3 secondi.
                // 1. Simula il tempo di lettura del sensore.
                
                Thread.sleep(3000); 
            }
        } catch (InterruptedException e) {
            // Se il thread viene interrotto bruscamente mentre dorme
            logger.severe("Monitor interrotto");
            Thread.currentThread().interrupt();
        }
    }
}