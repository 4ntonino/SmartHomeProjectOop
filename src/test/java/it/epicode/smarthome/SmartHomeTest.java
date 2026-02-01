package it.epicode.smarthome;

import it.epicode.smarthome.composite.HomeComponent;
import it.epicode.smarthome.composite.RoomGroup;
import it.epicode.smarthome.exception.DeviceException;
import it.epicode.smarthome.factory.DeviceFactory;
import it.epicode.smarthome.iterator.HomeComponentIterator;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

/**
 * Test JUnit per il progetto Smart Home.
 * Testa Factory, Composite e Iterator pattern.
 */
public class SmartHomeTest {
    
    private RoomGroup casa;
    private RoomGroup cucina;
    private HomeComponent luce;
    
    @Before
    public void setUp() throws DeviceException {
        // Preparo gli oggetti per i test
        casa = new RoomGroup("Casa Test");
        cucina = new RoomGroup("Cucina");
        luce = DeviceFactory.createDevice("LIGHT", "Luce Test", 100);
    }
    
    // ========== TEST FACTORY PATTERN ==========
    
    @Test
    public void testCreazioneLight() throws DeviceException {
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
    
    @Test(expected = DeviceException.class)
    public void testTipoNonValido() throws DeviceException {
        DeviceFactory.createDevice("FRIGO", "Frigo", 100);
    }
    
    @Test(expected = DeviceException.class)
    public void testNomeVuoto() throws DeviceException {
        DeviceFactory.createDevice("LIGHT", "", 100);
    }
    
    @Test(expected = DeviceException.class)
    public void testPotenzaNegativa() throws DeviceException {
        DeviceFactory.createDevice("LIGHT", "Luce", -50);
    }
    
    // ========== TEST COMPOSITE PATTERN ==========
    
    @Test
    public void testAggiungiComponente() {
        cucina.add(luce);
        assertEquals(1, cucina.getComponents().size());
    }
    
    @Test
    public void testConsumoSpento() {
        cucina.add(luce);
        assertEquals(0, cucina.getPowerConsumption(), 0.01);
    }
    
    @Test
    public void testConsumoAcceso() {
        cucina.add(luce);
        cucina.switchOn();
        assertEquals(100, cucina.getPowerConsumption(), 0.01);
    }
    
    @Test
    public void testAccensioneGruppo() {
        cucina.add(luce);
        cucina.switchOn();
        // Il consumo dovrebbe essere > 0 se acceso
        assertTrue(cucina.getPowerConsumption() > 0);
    }
    
    @Test
    public void testSpegnimentoGruppo() {
        cucina.add(luce);
        cucina.switchOn();
        cucina.switchOff();
        assertEquals(0, cucina.getPowerConsumption(), 0.01);
    }
    
    @Test
    public void testGruppoNidificato() throws DeviceException {
        HomeComponent luce2 = DeviceFactory.createDevice("LIGHT", "Luce2", 50);
        cucina.add(luce);
        cucina.add(luce2);
        casa.add(cucina);
        
        casa.switchOn();
        // 100 + 50 = 150W
        assertEquals(150, casa.getPowerConsumption(), 0.01);
    }
    
    // ========== TEST ITERATOR PATTERN ==========
    
    @Test
    public void testIteratorVuoto() {
        HomeComponentIterator it = casa.createIterator();
        assertFalse(it.hasNext());
    }
    
    @Test
    public void testIteratorConElementi() throws DeviceException {
        casa.add(cucina);
        HomeComponentIterator it = casa.createIterator();
        assertTrue(it.hasNext());
        assertEquals(cucina, it.next());
        assertFalse(it.hasNext());
    }
    
    @Test
    public void testIteratorReset() {
        casa.add(cucina);
        HomeComponentIterator it = casa.createIterator();
        it.next();
        assertFalse(it.hasNext());
        it.reset();
        assertTrue(it.hasNext());
    }
    
    @Test
    public void testContaDispositivi() throws DeviceException {
        HomeComponent luce2 = DeviceFactory.createDevice("LIGHT", "Luce2", 50);
        cucina.add(luce);
        cucina.add(luce2);
        casa.add(cucina);
        
        assertEquals(2, casa.contaDispositivi());
    }
}
