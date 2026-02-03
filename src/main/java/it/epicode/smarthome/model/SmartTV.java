package it.epicode.smarthome.model;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.logging.Logger;

/**
 * Rappresenta una TV smart nel sistema domotico.
 * 
 * Altra "foglia" del Composite, strutturalmente identica a SmartLight.
 * 
 * Potresti chiederti: "ma se è uguale alla luce, perché non usare una sola classe?"
 * Risposta: perché nel mondo reale una TV e una luce sono cose diverse.
 * In futuro potrei aggiungere metodi specifici tipo cambiaCanale(), regolaVolume(), ecc.
 * Separare le classi ora mi evita refactoring dopo.
 */
public class SmartTV implements HomeComponent {
    
    private static final Logger logger = Logger.getLogger(SmartTV.class.getName());
    
    private String name;
    private boolean isOn;
    private double watts;

    public SmartTV(String name, double watts) {
        this.name = name;
        this.watts = watts;
        this.isOn = false;
    }

    @Override
    public void switchOn() {
        this.isOn = true;
        logger.info("TV " + name + " -> ACCESA");
    }

    @Override
    public void switchOff() {
        this.isOn = false;
        logger.info("TV " + name + " -> SPENTA");
    }

    @Override
    public double getPowerConsumption() {
        return isOn ? watts : 0;
    }

    @Override
    public String getName() {
        return name;
    }

    public double getWatts() {
        return watts;
    }

    public boolean isOn() {
        return isOn;
    }

    @Override
    public void printStatus(String indent) {
        String status = isOn ? "[ON]" : "[OFF]";
        System.out.println(indent + "📺 " + name + " " + status + " (" + watts + "W)");
    }

    @Override
    public String toString() {
        return "SmartTV: " + name + " (" + watts + "W)";
    }
}