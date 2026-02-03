package it.epicode.smarthome.iterator;

import it.epicode.smarthome.composite.HomeComponent;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iteratore personalizzato per attraversare i componenti della casa.
 * 
 * ATTENZIONE: usare un semplice for-each NON è il pattern Iterator!
 * Il pattern richiede una classe separata che implementa Iterator<T>.
 * 
 * Perché mi serve?
 * RoomGroup usa internamente un ArrayList per tenere i suoi figli.
 * Senza questo iteratore, per scorrere gli elementi dovrei esporre
 * l'ArrayList con un getter pubblico, rompendo l'incapsulamento.
 * 
 * Con l'iterator invece, chi usa RoomGroup può scorrere i figli
 * senza sapere CHE struttura dati c'è sotto (ArrayList, LinkedList, array...).
 */
public class HomeComponentIterator implements Iterator<HomeComponent> {
    
    private List<HomeComponent> componenti;  // riferimento alla lista da scorrere
    private int posizioneCorrente;           // tiene traccia di dove sono arrivato

    /**
     * Ricevo la lista da iterare e parto dalla posizione 0.
     */
    public HomeComponentIterator(List<HomeComponent> componenti) {
        this.componenti = componenti;
        this.posizioneCorrente = 0;
    }

    /**
     * C'è ancora qualcosa da leggere?
     * 
     * Confronto la posizione corrente con la dimensione della lista.
     * Se sono alla posizione 3 e la lista ha 3 elementi (indici 0,1,2),
     * allora ho già finito -> restituisco false.
     */
    @Override
    public boolean hasNext() {
        return posizioneCorrente < componenti.size();
    }

    /**
     * Dammi il prossimo elemento e avanza il cursore.
     * 
     * Se chiamo next() quando non ci sono più elementi, lancio un'eccezione.
     * Questo è il comportamento standard di tutti gli Iterator in Java.
     */
    @Override
    public HomeComponent next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Non ci sono altri elementi!");
        }
        
        // Prendo l'elemento corrente, poi avanzo
        HomeComponent elemento = componenti.get(posizioneCorrente);
        posizioneCorrente++;
        return elemento;
    }

    /**
     * Metodo extra (non richiesto da Iterator) per ricominciare da capo.
     * Utile se voglio scorrere la lista più volte senza creare un nuovo iteratore.
     */
    public void reset() {
        posizioneCorrente = 0;
    }
}