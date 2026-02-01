package it.epicode.smarthome.factory;

import it.epicode.smarthome.composite.HomeComponent;
import it.epicode.smarthome.exception.DeviceException;
import it.epicode.smarthome.model.SmartLight;
import it.epicode.smarthome.model.SmartTV;
import it.epicode.smarthome.model.SmartThermostat;

/**
 * Factory per creare i dispositivi smart.
 * Pattern Factory: centralizza la creazione degli oggetti.
 */
public class DeviceFactory {

    /**
     * Crea un dispositivo in base al tipo specificato.
     * 
     * @param type tipo del dispositivo (LIGHT, TV, THERMOSTAT)
     * @param name nome del dispositivo
     * @param power potenza in Watt
     * @return il dispositivo creato
     * @throws DeviceException se i parametri non sono validi
     */
    public static HomeComponent createDevice(String type, String name, double power) 
            throws DeviceException {
        
        // Validazione input (importante per la sicurezza!)
        if (type == null || type.trim().isEmpty()) {
            throw new DeviceException("Il tipo di dispositivo non può essere vuoto");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new DeviceException("Il nome non può essere vuoto");
        }
        if (power < 0) {
            throw new DeviceException("La potenza non può essere negativa");
        }
        
        // Sanificazione del nome (rimuove caratteri strani)
        String nomePulito = name.trim();

        // Creazione dispositivo in base al tipo
        switch (type.toUpperCase()) {
            case "LIGHT":
                return new SmartLight(nomePulito, power);
            case "TV":
                return new SmartTV(nomePulito, power);
            case "THERMOSTAT":
                return new SmartThermostat(nomePulito, power);
            default:
                throw new DeviceException("Tipo dispositivo sconosciuto: " + type);
        }
    }
}
