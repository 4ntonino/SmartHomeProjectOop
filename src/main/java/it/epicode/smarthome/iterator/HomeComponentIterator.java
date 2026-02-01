package it.epicode.smarthome.iterator;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iteratore personalizzato per attraversare i componenti della casa.
 * Implementa il pattern Iterator come richiesto dalla consegna.
 * 
 * Nota: il semplice for-each NON conta come Iterator pattern!
 * Serve una classe che implementa Iterator esplicitamente.
 */
public class HomeComponentIterator implements Iterator<HomeComponent> {
    
    private List<HomeComponent> componenti;
    private int posizioneCorrente;
    
    /**
     * Costruttore.
     * @param componenti lista da iterare
     */
    public HomeComponentIterator(List<HomeComponent> componenti) {
        this.componenti = componenti;
        this.posizioneCorrente = 0;
    }
    
    /**
     * Verifica se ci sono altri elementi.
     */
    @Override
    public boolean hasNext() {
        return posizioneCorrente < componenti.size();
    }
    
    /**
     * Restituisce il prossimo elemento.
     */
    @Override
    public HomeComponent next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Non ci sono altri elementi!");
        }
        HomeComponent elemento = componenti.get(posizioneCorrente);
        posizioneCorrente++;
        return elemento;
    }
    
    /**
     * Ricomincia dall'inizio.
     */
    public void reset() {
        posizioneCorrente = 0;
    }
}
