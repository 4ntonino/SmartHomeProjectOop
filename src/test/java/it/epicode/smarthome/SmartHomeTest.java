package it.epicode.smarthome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

import it.epicode.smarthome.composite.HomeComponent;
import it.epicode.smarthome.composite.RoomGroup;
import it.epicode.smarthome.exception.DeviceException;
import it.epicode.smarthome.factory.DeviceFactory;
import it.epicode.smarthome.iterator.HomeComponentIterator;

/**
 * Classe di Unit Testing.
 * Verifico che ogni componente funzioni da solo prima di usarlo nel Main.
 */
public class SmartHomeTest {
    
    private RoomGroup casa;
    private RoomGroup cucina;
    private HomeComponent luce;
    
    // Eseguito prima di OGNI test.
    // Serve a partire sempre da una situazione pulita (oggetti nuovi).
    @Before
    public void setUp() throws DeviceException {
        casa = new RoomGroup("Casa Test");
        cucina = new RoomGroup("Cucina");
        luce = DeviceFactory.createDevice("LIGHT", "Luce Test", 100);
    }
    
    // --- Test Factory Pattern ---
    
    @Test
    public void testCreazioneLight() throws DeviceException {
        // Controllo che la factory crei l'oggetto giusto e non sia null
        HomeComponent light = DeviceFactory.createDevice("LIGHT", "Lampada", 60);
        assertNotNull(light);
        assertEquals("Lampada", light.getName());
    }
    
    @Test
    public void testCreazioneTV() throws DeviceException {
        HomeComponent tv = DeviceFactory.createDevice("TV", "Televisore", 150);
        assertNotNull(tv);
        assertEquals("Televisore", tv.getName());
    }
    
    @Test
    public void testCreazioneThermostat() throws DeviceException {
        HomeComponent termo = DeviceFactory.createDevice("THERMOSTAT", "Termostato", 1000);
        assertNotNull(termo);
    }
    
    // Test Negativi: verifico che il sistema blocchi i dati sbagliati
    
    @Test(expected = DeviceException.class)
    public void testTipoNonValido() throws DeviceException {
        // Deve fallire se chiedo un tipo che non esiste
        DeviceFactory.createDevice("FRIGO", "Frigo", 100);
    }
    
    @Test(expected = DeviceException.class)
    public void testNomeVuoto() throws DeviceException {
        // Deve fallire se il nome è vuoto
        DeviceFactory.createDevice("LIGHT", "", 100);
    }
    
    @Test(expected = DeviceException.class)
    public void testPotenzaNegativa() throws DeviceException {
        // La potenza non può essere negativa
        DeviceFactory.createDevice("LIGHT", "Luce", -50);
    }
    
    // --- Test Composite Pattern ---
    
    @Test
    public void testAggiungiComponente() {
        cucina.add(luce);
        // Verifico che la lista interna sia cresciuta
        assertEquals(1, cucina.getComponents().size());
    }
    
    @Test
    public void testConsumoSpento() {
        cucina.add(luce);
        // Appena aggiunto è spento, quindi consumo 0
        assertEquals(0, cucina.getPowerConsumption(), 0.01);
    }
    
    @Test
    public void testConsumoAcceso() {
        cucina.add(luce);
        cucina.switchOn();
        // Ora deve dare 100W
        assertEquals(100, cucina.getPowerConsumption(), 0.01);
    }
    
    @Test
    public void testAccensioneGruppo() {
        // Propagazione: accendo la stanza -> deve accendersi la luce dentro
        cucina.add(luce);
        cucina.switchOn();
        assertTrue(cucina.getPowerConsumption() > 0);
    }
    
    @Test
    public void testSpegnimentoGruppo() {
        // Propagazione: spengo la stanza -> deve spegnersi tutto
        cucina.add(luce);
        cucina.switchOn();
        cucina.switchOff();
        assertEquals(0, cucina.getPowerConsumption(), 0.01);
    }
    
    @Test
    public void testGruppoNidificato() throws DeviceException {
        // Testo la gerarchia completa: Casa -> Cucina -> Luci
        HomeComponent luce2 = DeviceFactory.createDevice("LIGHT", "Luce2", 50);
        
        cucina.add(luce);  // 100W
        cucina.add(luce2); // 50W
        casa.add(cucina);
        
        casa.switchOn();
        
        // Deve sommare tutto ricorsivamente: 100 + 50 = 150
        assertEquals(150, casa.getPowerConsumption(), 0.01);
    }
    
    // --- Test Iterator Pattern ---
    
    @Test
    public void testIteratorVuoto() {
        HomeComponentIterator it = casa.createIterator();
        assertFalse(it.hasNext());
    }
    
    @Test
    public void testIteratorConElementi() throws DeviceException {
        casa.add(cucina);
        HomeComponentIterator it = casa.createIterator();
        
        // Verifico che l'iteratore trovi l'elemento e poi finisca
        assertTrue(it.hasNext());
        assertEquals(cucina, it.next());
        assertFalse(it.hasNext());
    }
    
    @Test
    public void testIteratorReset() {
        casa.add(cucina);
        HomeComponentIterator it = casa.createIterator();
        
        it.next(); // Leggo tutto
        assertFalse(it.hasNext());
        
        it.reset(); // Ricomincio
        assertTrue(it.hasNext());
    }
    
    @Test
    public void testContaDispositivi() throws DeviceException {
        // Verifico il metodo ricorsivo che conta solo le foglie (luci/tv)
        HomeComponent luce2 = DeviceFactory.createDevice("LIGHT", "Luce2", 50);
        cucina.add(luce);
        cucina.add(luce2);
        casa.add(cucina);
        
        assertEquals(2, casa.contaDispositivi());
    }
}