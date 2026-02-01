package it.epicode.smarthome.model;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.logging.Logger;

/**
 * Rappresenta un termostato smart.
 */
public class SmartThermostat implements HomeComponent {
    private static final Logger logger = Logger.getLogger(SmartThermostat.class.getName());
    
    private String name;
    private boolean isOn;
    private double watts;
    private double temperatura;

    public SmartThermostat(String name, double watts) {
        this.name = name;
        this.watts = watts;
        this.isOn = false;
        this.temperatura = 20.0; // temperatura di default
    }

    @Override
    public void switchOn() {
        this.isOn = true;
        logger.info("Termostato " + name + " -> ACCESO");
    }

    @Override
    public void switchOff() {
        this.isOn = false;
        logger.info("Termostato " + name + " -> SPENTO");
    }

    @Override
    public double getPowerConsumption() {
        return isOn ? watts : 0;
    }

    @Override
    public String getName() {
        return name;
    }
    
    public double getTemperatura() {
        return temperatura;
    }
    
    public void setTemperatura(double temp) {
        this.temperatura = temp;
    }

    @Override
    public void printStatus(String indent) {
        String status = isOn ? "[ON]" : "[OFF]";
        System.out.println(indent + "🌡️ " + name + " " + status + " (" + watts + "W) - " + temperatura + "°C");
    }
    
    @Override
    public String toString() {
        return "SmartThermostat: " + name + " (" + watts + "W)";
    }
}
