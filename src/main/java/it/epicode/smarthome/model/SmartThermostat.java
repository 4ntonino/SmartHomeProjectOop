package it.epicode.smarthome.model;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.logging.Logger;

/**
 * Rappresenta un termostato smart nel sistema domotico.
 * 
 * Come SmartLight, anche questa è una "foglia" del Composite.
 * La differenza è che il termostato ha una proprietà in più: la temperatura.
 * 
 * Nota: il termostato è il dispositivo più "energivoro" del progetto (1500W),
 * lo uso apposta per testare il meccanismo di sovraccarico.
 */
public class SmartThermostat implements HomeComponent {
    
    private static final Logger logger = Logger.getLogger(SmartThermostat.class.getName());
    
    private String name;
    private boolean isOn;
    private double watts;
    private double temperatura;  // proprietà specifica del termostato

    /**
     * Costruttore: il termostato parte spento con temperatura di default 20°C.
     * 
     * Ho scelto 20°C come default perché è una temperatura "comfort" standard,
     * così ha senso anche dal punto di vista del dominio.
     */
    public SmartThermostat(String name, double watts) {
        this.name = name;
        this.watts = watts;
        this.isOn = false;
        this.temperatura = 20.0;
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

    /**
     * Stessa logica della luce: se è spento, consuma 0.
     * Quando è acceso consuma parecchio (tipo 1500W), ecco perché
     * fa scattare facilmente l'allarme di sovraccarico nel demo.
     */
    @Override
    public double getPowerConsumption() {
        return isOn ? watts : 0;
    }

    @Override
    public String getName() {
        return name;
    }

    // Getter e setter per la temperatura (specifici del termostato)
    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temp) {
        this.temperatura = temp;
    }

    /**
     * Stampa lo stato mostrando anche la temperatura impostata.
     * L'emoji 🌡️ lo distingue visivamente dagli altri dispositivi.
     */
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