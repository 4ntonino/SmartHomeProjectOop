package it.epicode.smarthome.iterator;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Implementazione concreta dell'Iterator.
 * * SCOPO: Garantire l'incapsulamento.
 * RoomGroup ha una lista interna (ArrayList), ma non voglio esporla con un getter pubblico.
 * Grazie a questa classe, il Main può scorrere gli elementi senza accedere direttamente alla lista.
 */
public class HomeComponentIterator implements Iterator<HomeComponent> {
    
    private List<HomeComponent> componenti;
    private int posizioneCorrente = 0; // Cursore per tenere traccia del punto in cui siamo

    public HomeComponentIterator(List<HomeComponent> componenti) {
        this.componenti = componenti;
    }

    /**
     * Controlla se il cursore è arrivato alla fine della lista.
     */
    @Override
    public boolean hasNext() {
        // Se la posizione attuale è minore della dimensione, c'è ancora roba da leggere.
        return posizioneCorrente < componenti.size();
    }

    /**
     * Restituisce l'elemento corrente e sposta il cursore avanti di uno.
     */
    @Override
    public HomeComponent next() {
        if (!hasNext()) {
            // Comportamento standard Java: se chiami next() alla fine, deve esplodere.
            throw new NoSuchElementException("Nessun elemento rimasto da iterare.");
        }
        
        // Logica classica: prendo l'oggetto -> incremento indice -> ritorno oggetto
        HomeComponent elemento = componenti.get(posizioneCorrente);
        posizioneCorrente++;
        return elemento;
    }

    /**
     * Utility per ripartire dall'inizio senza dover creare un nuovo oggetto Iterator.
     */
    public void reset() {
        posizioneCorrente = 0;
    }
}