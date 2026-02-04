package it.epicode.smarthome.composite;

/**
 * Interfaccia base (Component) del pattern Composite.
 * * Definisce il "contratto" che tutti devono rispettare:
 * sia i dispositivi singoli (Foglie) che i gruppi di stanze (Composite).
 * * Vantaggio: Il Main usa questa interfaccia e non deve preoccuparsi
 * se sta maneggiando una singola lampadina o un'intera villa.
 */
public interface HomeComponent {

    String getName();

    // Metodo chiave per il monitoraggio energetico.
    // - Se è un dispositivo: restituisce il suo consumo attuale.
    // - Se è una stanza: restituisce la SOMMA dei consumi interni (ricorsivamente).
    double getPowerConsumption();

    void switchOn();

    void switchOff();

    // Serve per stampare la struttura ad albero in console.
    // 'indent' è la stringa di spaziatura per creare l'effetto visivo a gradini.
    void printStatus(String indent);
}