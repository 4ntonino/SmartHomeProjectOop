package it.epicode.smarthome.exception;

/**
 * Eccezione personalizzata per errori dei dispositivi.
 * Implementa Exception Shielding: nasconde i dettagli tecnici all'utente.
 */
public class DeviceException extends Exception {
    
    public DeviceException(String message) {
        super(message);
    }
    
    // Costruttore che "avvolge" un'altra eccezione (Exception Shielding)
    public DeviceException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Restituisce un messaggio sicuro per l'utente.
     * Non mostra dettagli tecnici come stack trace.
     */
    public String getMessaggioUtente() {
        return "Errore: " + getMessage();
    }
}
