package it.epicode.smarthome.concurrency;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.logging.Logger;

/**
 * Monitor energetico che controlla il consumo in un thread separato.
 * Implementa Runnable per il multithreading.
 */
public class EnergyMonitor implements Runnable {
    private static final Logger logger = Logger.getLogger(EnergyMonitor.class.getName());
    
    private HomeComponent wholeHouse;
    private double maxWatt;
    private boolean running = true;

    public EnergyMonitor(HomeComponent house, double maxWatt) {
        this.wholeHouse = house;
        this.maxWatt = maxWatt;
    }

    /**
     * Ferma il monitoraggio.
     */
    public void stop() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            while (running) {
                double currentLoad = wholeHouse.getPowerConsumption();
                
                if (currentLoad > maxWatt) {
                    logger.warning("⚠️ ALLARME SOVRACCARICO! Consumo: " + currentLoad + "W (Max: " + maxWatt + "W)");
                } else {
                    logger.info("✅ Consumo nella norma: " + currentLoad + "W");
                }

                Thread.sleep(3000); // Controlla ogni 3 secondi
            }
        } catch (InterruptedException e) {
            logger.severe("Monitor interrotto");
            Thread.currentThread().interrupt();
        }
    }
}
