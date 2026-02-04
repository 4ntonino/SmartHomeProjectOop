package it.epicode.smarthome.composite;

import it.epicode.smarthome.iterator.HomeComponentIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Classe "Composite" del pattern.
 * Rappresenta un nodo che può avere figli (es. una Stanza contiene dispositivi, 
 * una Casa contiene Stanze).
 * * Gestisce una lista di componenti e delega le operazioni ai figli.
 */
public class RoomGroup implements HomeComponent {
    private static final Logger logger = Logger.getLogger(RoomGroup.class.getName());
    
    private String name;
    // Uso una lista generica, ma grazie all'Iterator potrei cambiarla 
    // in un Set o Array senza rompere il codice esterno.
    private List<HomeComponent> components = new ArrayList<>();

    public RoomGroup(String name) {
        this.name = name;
    }

    /**
     * Metodo per costruire l'albero (aggiungo foglie o altri gruppi).
     */
    public void add(HomeComponent component) {
        if (component != null) {
            components.add(component);
        }
    }
    
    public void remove(HomeComponent component) {
        components.remove(component);
    }
    
    // Serve solo alla Factory dell'Iterator, non dovrei usarlo fuori.
    public List<HomeComponent> getComponents() {
        return components;
    }
    
    /**
     * [PATTERN ITERATOR]
     * Invece di far ciclare la lista direttamente dall'esterno,
     * fornisco un oggetto specializzato nel farlo.
     */
    public HomeComponentIterator createIterator() {
        return new HomeComponentIterator(components);
    }

    @Override
    public void switchOn() {
        logger.info("Master Switch ON: " + name);
        
        // PROPAGAZIONE (Cuore del Composite)
        // Scorro tutti i figli e accendo anche loro.
        // Se un figlio è un'altra stanza, si ripeterà ricorsivamente.
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            c.switchOn();
        }
    }

    @Override
    public void switchOff() {
        logger.info("Master Switch OFF: " + name);
        
        // Spegne tutto l'albero sotto.
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            c.switchOff();
        }
    }

    @Override
    public double getPowerConsumption() {
        double totale = 0;
        
        // AGGREGAZIONE
        // Chiedo a ogni figlio quanto consuma e sommo tutto.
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
        // Stampo me stesso...
        System.out.println(indent + "🏠 GRUPPO: " + name + " (Carico: " + getPowerConsumption() + "W)");
        
        // ...e poi chiedo ai figli di stamparsi, aumentando l'indentazione
        // per creare l'effetto visivo a gradini nella console.
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            c.printStatus(indent + "   ");
        }
    }
    
    /**
     * Metodo extra per contare quanti dispositivi "foglia" ci sono in totale.
     * Usa la ricorsione.
     */
    public int contaDispositivi() {
        int count = 0;
        HomeComponentIterator iterator = createIterator();
        while (iterator.hasNext()) {
            HomeComponent c = iterator.next();
            if (c instanceof RoomGroup) {
                // Se trovo un gruppo, scendo in profondità (Ricorsione)
                count += ((RoomGroup) c).contaDispositivi();
            } else {
                // Se è una foglia (dispositivo), incremento
                count++;
            }
        }
        return count;
    }
}