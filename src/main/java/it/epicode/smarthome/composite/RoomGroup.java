package it.epicode.smarthome.composite;

import it.epicode.smarthome.iterator.HomeComponentIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Rappresenta un gruppo di componenti (es. una stanza o l'intera casa).
 * Pattern Composite: può contenere altri gruppi o dispositivi singoli.
 */
public class RoomGroup implements HomeComponent {
    private static final Logger logger = Logger.getLogger(RoomGroup.class.getName());
    
    private String name;
    private List<HomeComponent> components = new ArrayList<>();

    public RoomGroup(String name) {
        this.name = name;
    }

    /**
     * Aggiunge un componente al gruppo.
     */
    public void add(HomeComponent component) {
        if (component != null) {
            components.add(component);
        }
    }
    
    /**
     * Rimuove un componente dal gruppo.
     */
    public void remove(HomeComponent component) {
        components.remove(component);
    }
    
    /**
     * Restituisce la lista dei componenti.
     * Usato per l'iteratore.
     */
    public List<HomeComponent> getComponents() {
        return components;
    }
    
    /**
     * Crea un iteratore per attraversare i componenti.
     * QUESTO E' IL PATTERN ITERATOR!
     */
    public HomeComponentIterator createIterator() {
        return new HomeComponentIterator(components);
    }

    @Override
    public void switchOn() {
        logger.info("Master Switch ON: " + name);
        
        // Uso l'iterator invece del for-each normale
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            c.switchOn();
        }
    }

    @Override
    public void switchOff() {
        logger.info("Master Switch OFF: " + name);
        
        // Uso l'iterator
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            c.switchOff();
        }
    }

    @Override
    public double getPowerConsumption() {
        double totale = 0;
        
        // Uso l'iterator per calcolare il consumo totale
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            totale += c.getPowerConsumption();
        }
        
        return totale;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void printStatus(String indent) {
        System.out.println(indent + "🏠 GRUPPO: " + name + " (Carico: " + getPowerConsumption() + "W)");
        
        // Uso l'iterator per stampare lo stato
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            c.printStatus(indent + "   ");
        }
    }
    
    /**
     * Conta quanti dispositivi ci sono nel gruppo (ricorsivo).
     */
    public int contaDispositivi() {
        int count = 0;
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            if (c instanceof RoomGroup) {
                // Se è un gruppo, conta ricorsivamente
                count += ((RoomGroup) c).contaDispositivi();
            } else {
                count++;
            }
        }
        return count;
    }
}
