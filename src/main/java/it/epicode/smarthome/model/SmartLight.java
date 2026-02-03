package it.epicode.smarthome.model;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.logging.Logger;

/**
 * Rappresenta una luce smart nel sistema domotico.
 * 
 * Questa è una classe "foglia" nel pattern Composite: non può contenere
 * altri componenti, è un elemento finale della gerarchia.
 * 
 * Implementa HomeComponent, quindi può essere trattata allo stesso modo
 * di una stanza o dell'intera casa (polimorfismo in azione).
 */
public class SmartLight implements HomeComponent {
    
    private static final Logger logger = Logger.getLogger(SmartLight.class.getName());
    
    private String name;
    private boolean isOn;      // stato acceso/spento
    private double watts;      // consumo in Watt quando è accesa

    /**
     * Costruttore: una luce nasce sempre SPENTA.
     * Devo specificare nome e potenza (es: "Luce Cucina", 100W)
     */
    public SmartLight(String name, double watts) {
        this.name = name;
        this.watts = watts;
        this.isOn = false;  // di default parte spenta, come nella realtà
    }

    /**
     * Accende la luce.
     * Nota: da questo momento getPowerConsumption() restituirà i watt reali
     */
    @Override
    public void switchOn() {
        this.isOn = true;
        logger.info("Device " + name + " -> ACCESO");
    }

    /**
     * Spegne la luce.
     * Il consumo torna a 0W.
     */
    @Override
    public void switchOff() {
        this.isOn = false;
        logger.info("Device " + name + " -> SPENTO");
    }

    /**
     * Restituisce il consumo ATTUALE.
     * 
     * Uso l'operatore ternario: se è accesa ritorno i watt, altrimenti 0.
     * Questo è fondamentale per il calcolo del consumo totale della casa.
     */
    @Override
    public double getPowerConsumption() {
        return isOn ? watts : 0;
    }

    @Override
    public String getName() {
        return name;
    }

    // Getter aggiuntivi per accedere ai dati del dispositivo
    public double getWatts() {
        return watts;
    }

    public boolean isOn() {
        return isOn;
    }

    /**
     * Stampa lo stato con indentazione per mostrare la gerarchia.
     * L'emoji 💡 rende subito riconoscibile che è una luce.
     */
    @Override
    public void printStatus(String indent) {
        String status = isOn ? "[ON]" : "[OFF]";
        System.out.println(indent + "💡 " + name + " " + status + " (" + watts + "W)");
    }

    @Override
    public String toString() {
        return "SmartLight: " + name + " (" + watts + "W)";
    }
}