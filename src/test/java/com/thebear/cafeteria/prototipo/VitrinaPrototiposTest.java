package com.thebear.cafeteria.prototipo;

import com.thebear.cafeteria.util.Moneda;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas del patrón Prototype: clonación profunda de panes.
 */
public class VitrinaPrototiposTest {

    /**
     * Crea una instancia de {@code VitrinaPrototiposTest}.
     */
    public VitrinaPrototiposTest() {
        // Sin estado inicial que configurar.
    }

    /** Vitrina con el surtido de la casa. */
    private VitrinaPrototipos vitrina;

    /** Crea una vitrina nueva antes de cada prueba. */
    @Before
    public void prepararVitrina() {
        vitrina = VitrinaPrototipos.conSurtidoDeLaCasa();
    }

    /** El clon es otro objeto, del mismo tipo y con los mismos datos. */
    @Test
    public void elClonEsUnObjetoDistintoConLosMismosDatos() {
        PanDulce primera = vitrina.obtenerPieza("croissant-clasico");
        PanDulce segunda = vitrina.obtenerPieza("croissant-clasico");
        assertNotSame(primera, segunda);
        assertTrue(segunda instanceof Croissant);
        assertEquals(primera.obtenerNombre(), segunda.obtenerNombre());
        assertEquals(primera.obtenerIngredientes(), segunda.obtenerIngredientes());
        assertEquals(primera.obtenerDecoracion(), segunda.obtenerDecoracion());
    }

    /** La decoración se copia en profundidad: no se comparte la referencia. */
    @Test
    public void laDecoracionNoSeComparte() {
        PanDulce primera = vitrina.obtenerPieza("dona-glaseada");
        PanDulce segunda = vitrina.obtenerPieza("dona-glaseada");
        assertNotSame(primera.obtenerDecoracion(), segunda.obtenerDecoracion());
        primera.obtenerDecoracion().cambiarCobertura("chocolate");
        assertEquals("glaseado de vainilla", segunda.obtenerDecoracion().obtenerCobertura());
    }

    /** Agregar un ingrediente a un clon no afecta al modelo. */
    @Test
    public void losIngredientesNoSeComparten() {
        PanDulce clon = vitrina.obtenerPieza("concha-vainilla");
        int ingredientesOriginales = clon.obtenerIngredientes().size();
        clon.agregarIngrediente("Nata");
        PanDulce otro = vitrina.obtenerPieza("concha-vainilla");
        assertEquals(ingredientesOriginales, otro.obtenerIngredientes().size());
        assertFalse(otro.obtenerIngredientes().contains("Nata"));
    }

    /** Hornear un lote produce la cantidad pedida de piezas independientes. */
    @Test
    public void horneaLotesIndependientes() {
        List<PanDulce> lote = vitrina.hornearLote("dona-glaseada", 6);
        assertEquals(6, lote.size());
        lote.get(0).cambiarPrecio(Moneda.de("40.00"));
        assertEquals(Moneda.de("32.00"), lote.get(5).obtenerPrecio());
    }

    /** Pedir un prototipo inexistente es un error. */
    @Test(expected = IllegalArgumentException.class)
    public void rechazaClaveInexistente() {
        vitrina.obtenerPieza("pastel-inexistente");
    }

    /** Un lote de cero piezas no tiene sentido. */
    @Test(expected = IllegalArgumentException.class)
    public void rechazaLoteVacio() {
        vitrina.hornearLote("dona-glaseada", 0);
    }

    /** Se pueden registrar prototipos nuevos (temporada). */
    @Test
    public void registraNuevosPrototipos() {
        vitrina.registrar("concha-temporada", new Concha("Concha de calabaza",
                Moneda.de("30.00"), new Decoracion("costra de calabaza", "canela")));
        assertTrue(vitrina.obtenerClaves().contains("concha-temporada"));
        assertEquals("Concha de calabaza", vitrina.obtenerPieza("concha-temporada").obtenerNombre());
    }

    /** Modificar el objeto original después de registrarlo no altera la vitrina. */
    @Test
    public void laVitrinaGuardaUnaCopiaDelModelo() {
        Dona original = new Dona("Dona de prueba", Moneda.de("30.00"), new Decoracion("glaseado", "nuez"));
        vitrina.registrar("dona-prueba", original);
        original.cambiarNombre("Nombre alterado");
        original.obtenerDecoracion().cambiarCobertura("alterada");
        PanDulce clon = vitrina.obtenerPieza("dona-prueba");
        assertEquals("Dona de prueba", clon.obtenerNombre());
        assertEquals("glaseado", clon.obtenerDecoracion().obtenerCobertura());
    }

    /** No se puede registrar un prototipo nulo. */
    @Test(expected = IllegalArgumentException.class)
    public void rechazaPrototipoNulo() {
        vitrina.registrar("vacio", null);
    }
}
