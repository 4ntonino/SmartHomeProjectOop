package it.epicode.smarthome.composite;

/**
 * Interfaccia base per tutti i componenti della smart home.
 * Usata nel pattern Composite.
 */
public interface HomeComponent {
    String getName();
    double getPowerConsumption();
    void switchOn();
    void switchOff();
    void printStatus(String indent);
}
