package it.epicode.smarthome.io;

import it.epicode.smarthome.composite.HomeComponent;
import it.epicode.smarthome.composite.RoomGroup;
import it.epicode.smarthome.exception.DeviceException;
import it.epicode.smarthome.factory.DeviceFactory;
import it.epicode.smarthome.iterator.HomeComponentIterator;
import it.epicode.smarthome.model.SmartLight;
import it.epicode.smarthome.model.SmartTV;
import it.epicode.smarthome.model.SmartThermostat;

import java.io.*;
import java.util.logging.Logger;

/**
 * Gestisce il salvataggio e caricamento della configurazione su file.
 * Implementa Java I/O come richiesto dalla consegna.
 */
public class ConfigurazioneManager {
    
    private static final Logger logger = Logger.getLogger(ConfigurazioneManager.class.getName());
    private static final String FILE_PATH = "data/configurazione.txt";
    
    /**
     * Salva la configurazione della casa su file.
     */
    public void salvaConfigurazione(RoomGroup casa) throws DeviceException {
        // Creo la cartella data se non esiste
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdir();
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            // Scrivo un'intestazione
            writer.write("# Configurazione Smart Home");
            writer.newLine();
            writer.write("# Nome Casa: " + casa.getName());
            writer.newLine();
            writer.newLine();
            
            // Salvo tutti i componenti
            salvaComponente(writer, casa, 0);
            
            logger.info("Configurazione salvata in: " + FILE_PATH);
            
        } catch (IOException e) {
            // Exception Shielding: nascondo il dettaglio tecnico
            throw new DeviceException("Errore nel salvataggio della configurazione", e);
        }
    }
    
    /**
     * Metodo ricorsivo per salvare un componente e i suoi figli.
     */
    private void salvaComponente(BufferedWriter writer, HomeComponent comp, int livello) 
            throws IOException {
        
        String indent = "  ".repeat(livello);
        
        if (comp instanceof RoomGroup) {
            RoomGroup gruppo = (RoomGroup) comp;
            writer.write(indent + "GRUPPO:" + gruppo.getName());
            writer.newLine();
            
            // Uso l'iterator per attraversare i figli
            HomeComponentIterator iterator = gruppo.createIterator();
            while (iterator.hasNext()) {
                salvaComponente(writer, iterator.next(), livello + 1);
            }
            
        } else if (comp instanceof SmartLight) {
            SmartLight luce = (SmartLight) comp;
            writer.write(indent + "LIGHT:" + luce.getName() + ":" + luce.getWatts());
            writer.newLine();
            
        } else if (comp instanceof SmartTV) {
            SmartTV tv = (SmartTV) comp;
            writer.write(indent + "TV:" + tv.getName() + ":" + tv.getWatts());
            writer.newLine();
            
        } else if (comp instanceof SmartThermostat) {
            SmartThermostat termo = (SmartThermostat) comp;
            writer.write(indent + "THERMOSTAT:" + termo.getName() + ":" + termo.getPowerConsumption());
            writer.newLine();
        }
    }
    
    /**
     * Carica la configurazione da file.
     * Restituisce null se il file non esiste.
     */
    public RoomGroup caricaConfigurazione() throws DeviceException {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            logger.info("File configurazione non trovato, verrà creata nuova casa");
            return null;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            RoomGroup casa = null;
            RoomGroup gruppoCorrente = null;
            String linea;
            
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                
                // Salto righe vuote e commenti
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                
                // Parsing della riga
                if (linea.startsWith("GRUPPO:")) {
                    String nome = linea.substring(7);
                    RoomGroup nuovoGruppo = new RoomGroup(nome);
                    
                    if (casa == null) {
                        casa = nuovoGruppo;
                        gruppoCorrente = casa;
                    } else {
                        gruppoCorrente.add(nuovoGruppo);
                        gruppoCorrente = nuovoGruppo;
                    }
                    
                } else if (linea.contains(":")) {
                    String[] parti = linea.split(":");
                    if (parti.length >= 3) {
                        String tipo = parti[0];
                        String nome = parti[1];
                        double watt = Double.parseDouble(parti[2]);
                        
                        HomeComponent device = DeviceFactory.createDevice(tipo, nome, watt);
                        if (gruppoCorrente != null) {
                            gruppoCorrente.add(device);
                        }
                    }
                }
            }
            
            logger.info("Configurazione caricata da: " + FILE_PATH);
            return casa;
            
        } catch (IOException e) {
            throw new DeviceException("Errore nel caricamento della configurazione", e);
        } catch (NumberFormatException e) {
            throw new DeviceException("Formato file non valido", e);
        }
    }
    
    /**
     * Verifica se esiste un file di configurazione salvato.
     */
    public boolean esisteConfigurazione() {
        return new File(FILE_PATH).exists();
    }
}
