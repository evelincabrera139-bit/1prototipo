package com.thebear.cafeteria.prototipo;

import com.thebear.cafeteria.util.Moneda;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> de la actividad Prototype (GoF).
 *
 * <p>Cada prueba lleva en su nombre el criterio que comprueba:</p>
 * <ul>
 *   <li><b>CA1</b> · Se clona un prototipo configurado mediante una interfaz de copia explícita.</li>
 *   <li><b>CA2</b> · La copia conserva los valores requeridos.</li>
 *   <li><b>CA3</b> · Modificar la copia no cambia el original (incluido el estado mutable anidado), y viceversa.</li>
 *   <li><b>CA4</b> · El cliente crea objetos sin acoplarse a la clase concreta.</li>
 *   <li><b>CA5</b> · Comportamiento de los atributos relevantes (copia profunda vs. superficial).</li>
 * </ul>
 */
public class CriteriosAceptacionPrototypeTest {

    /** Prototipo configurado: dona de chocolate con chispas y relleno. */
    private Dona modelo;

    /**
     * Crea una instancia de {@code CriteriosAceptacionPrototypeTest}.
     */
    public CriteriosAceptacionPrototypeTest() {
        // El prototipo se configura antes de cada prueba.
    }

    /** Configura el prototipo antes de cada prueba (el "trabajo costoso" que no se repite). */
    @Before
    public void configurarPrototipo() {
        modelo = new Dona("Dona de chocolate", Moneda.de("35.00"),
                new Decoracion("glaseado de chocolate", "chispas de colores"));
        modelo.agregarIngrediente("Relleno de cajeta");
    }

    // ------------------------------------------------------------------ CA1

    /**
     * CA1 · El método de copia está declarado en una interfaz explícita y tipada.
     *
     * @throws NoSuchMethodException si no existe el método consultado por reflexión
     */
    @Test
    public void ca1_laCopiaSeDeclaraEnUnaInterfazExplicita() throws NoSuchMethodException {
        Method clonar = Prototipo.class.getMethod("clonar");
        assertTrue(Prototipo.class.isInterface());
        assertTrue(Prototipo.class.isAssignableFrom(PanDulce.class));
        assertTrue(Prototipo.class.isAssignableFrom(Decoracion.class));
        assertEquals("clonar", clonar.getName());
        assertFalse("No se usa Object.clone(): la copia es explícita", Cloneable.class.isAssignableFrom(PanDulce.class));
    }

    /** CA1 · Clonar a través de la interfaz devuelve un objeto nuevo de la misma clase concreta. */
    @Test
    public void ca1_clonarPorLaInterfazDevuelveOtroObjetoDeLaMismaClase() {
        Prototipo<PanDulce> prototipo = modelo;           // el cliente solo ve la interfaz
        PanDulce copia = prototipo.clonar();
        assertNotSame(modelo, copia);
        assertSame(Dona.class, copia.getClass());
    }

    // ------------------------------------------------------------------ CA2

    /** CA2 · La copia conserva todos los valores del prototipo configurado. */
    @Test
    public void ca2_laCopiaConservaLosValores() {
        PanDulce copia = modelo.clonar();
        assertEquals(modelo.obtenerNombre(), copia.obtenerNombre());
        assertEquals(modelo.obtenerPrecio(), copia.obtenerPrecio());
        assertEquals(modelo.obtenerGramos(), copia.obtenerGramos());
        assertEquals(modelo.obtenerMinutosHorneado(), copia.obtenerMinutosHorneado());
        assertEquals(modelo.obtenerFamilia(), copia.obtenerFamilia());
        assertEquals(modelo.obtenerIngredientes(), copia.obtenerIngredientes());
        assertTrue(copia.obtenerIngredientes().contains("Relleno de cajeta"));
        assertEquals(modelo.obtenerDecoracion(), copia.obtenerDecoracion());
    }

    // ------------------------------------------------------------------ CA3

    /** CA3 · Cambiar los atributos simples de la copia no cambia el original. */
    @Test
    public void ca3_modificarLaCopiaNoCambiaElOriginal() {
        PanDulce copia = modelo.clonar();
        copia.cambiarNombre("Dona de cumpleaños");
        copia.cambiarPrecio(Moneda.de("50.00"));
        assertEquals("Dona de chocolate", modelo.obtenerNombre());
        assertEquals(Moneda.de("35.00"), modelo.obtenerPrecio());
    }

    /** CA3 · Estado mutable anidado (lista de ingredientes): no se comparte. */
    @Test
    public void ca3_laListaDeIngredientesEsIndependiente() {
        PanDulce copia = modelo.clonar();
        copia.agregarIngrediente("Velita de azúcar");
        assertFalse(modelo.obtenerIngredientes().contains("Velita de azúcar"));
        assertEquals(modelo.obtenerIngredientes().size() + 1, copia.obtenerIngredientes().size());
    }

    /** CA3 · Estado mutable anidado (objeto Decoracion): se clona, no se comparte. */
    @Test
    public void ca3_laDecoracionAnidadaEsIndependiente() {
        PanDulce copia = modelo.clonar();
        assertNotSame(modelo.obtenerDecoracion(), copia.obtenerDecoracion());
        copia.obtenerDecoracion().cambiarCobertura("glaseado de fresa");
        copia.obtenerDecoracion().cambiarTopping("nuez");
        assertEquals("glaseado de chocolate", modelo.obtenerDecoracion().obtenerCobertura());
        assertEquals("chispas de colores", modelo.obtenerDecoracion().obtenerTopping());
    }

    /** CA3 · También en sentido inverso: cambiar el original no altera copias ya hechas. */
    @Test
    public void ca3_modificarElOriginalNoCambiaLasCopias() {
        PanDulce copia = modelo.clonar();
        modelo.cambiarNombre("Dona descontinuada");
        modelo.agregarIngrediente("Coco");
        modelo.obtenerDecoracion().cambiarCobertura("sin glaseado");
        assertEquals("Dona de chocolate", copia.obtenerNombre());
        assertFalse(copia.obtenerIngredientes().contains("Coco"));
        assertEquals("glaseado de chocolate", copia.obtenerDecoracion().obtenerCobertura());
    }

    // ------------------------------------------------------------------ CA4

    /**
     * CA4 · El registro entrega piezas por clave con tipo abstracto: el cliente no ve clases concretas.
     *
     * @throws NoSuchMethodException si no existe el método consultado por reflexión
     */
    @Test
    public void ca4_elClienteTrabajaConLaAbstraccion() throws NoSuchMethodException {
        Method obtenerPieza = VitrinaPrototipos.class.getMethod("obtenerPieza", String.class);
        assertSame(PanDulce.class, obtenerPieza.getReturnType());
        assertTrue(Modifier.isAbstract(PanDulce.class.getModifiers()));
        PanDulce pieza = VitrinaPrototipos.conSurtidoDeLaCasa().obtenerPieza("croissant-clasico");
        assertEquals("Hojaldre", pieza.obtenerFamilia());     // se usa sin saber que es un Croissant
    }

    /** CA4 · Un prototipo de una clase nueva se clona sin modificar la vitrina ni el cliente. */
    @Test
    public void ca4_admitePrototiposDeClasesNuevasSinCambiarElCliente() {
        VitrinaPrototipos vitrina = new VitrinaPrototipos();
        vitrina.registrar("rol-canela", new RolCanela());
        List<PanDulce> lote = vitrina.hornearLote("rol-canela", 3);
        assertEquals(3, lote.size());
        assertTrue(lote.stream().allMatch(p -> p instanceof RolCanela));
        assertEquals("Rol de canela", lote.get(0).obtenerNombre());
    }

    // ------------------------------------------------------------------ CA5

    /**
     * CA5 · Los atributos inmutables (String y BigDecimal) se copian de forma
     * <b>superficial</b> a propósito: compartir la referencia es seguro.
     */
    @Test
    public void ca5_losInmutablesSeCompartenDeFormaSegura() {
        PanDulce copia = modelo.clonar();
        assertSame(modelo.obtenerNombre(), copia.obtenerNombre());
        assertSame(modelo.obtenerPrecio(), copia.obtenerPrecio());
        BigDecimal precioOriginal = modelo.obtenerPrecio();
        copia.cambiarPrecio(Moneda.de("99.00"));                 // reasigna, no muta
        assertSame(precioOriginal, modelo.obtenerPrecio());
    }

    /** CA5 · Las piezas de un mismo lote son independientes entre sí. */
    @Test
    public void ca5_lasPiezasDeUnLoteSonIndependientes() {
        VitrinaPrototipos vitrina = new VitrinaPrototipos();
        vitrina.registrar("dona-chocolate", modelo);
        List<PanDulce> lote = vitrina.hornearLote("dona-chocolate", 5);
        lote.get(0).obtenerDecoracion().cambiarTopping("almendra");
        lote.get(0).cambiarPrecio(Moneda.de("40.00"));
        for (PanDulce pieza : lote.subList(1, 5)) {
            assertEquals("chispas de colores", pieza.obtenerDecoracion().obtenerTopping());
            assertEquals(Moneda.de("35.00"), pieza.obtenerPrecio());
            assertNotSame(lote.get(0).obtenerDecoracion(), pieza.obtenerDecoracion());
        }
        assertNotEquals(lote.get(0).obtenerDecoracion(), lote.get(1).obtenerDecoracion());
    }

    /** CA5 · Desde fuera no se puede alterar la lista de ingredientes sin pasar por la pieza. */
    @Test(expected = UnsupportedOperationException.class)
    public void ca5_laListaExpuestaEsDeSoloLectura() {
        modelo.clonar().obtenerIngredientes().add("Ingrediente intruso");
    }

    /** Prototipo concreto creado solo para la prueba CA4 (la vitrina no lo conoce). */
    private static final class RolCanela extends PanDulce {

        /** Crea el rol de canela modelo. */
        private RolCanela() {
            super("Rol de canela", Moneda.de("38.00"), 95, 20,
                    List.of("Harina", "Mantequilla", "Canela", "Azúcar mascabado"),
                    new Decoracion("glaseado de queso crema", "canela molida"));
        }

        /**
         * Constructor de copia.
         *
         * @param original rol a copiar
         */
        private RolCanela(RolCanela original) {
            super(original);
        }

        /** {@inheritDoc} */
        @Override
        public RolCanela clonar() {
            return new RolCanela(this);
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerFamilia() {
            return "Pan de levadura enriquecido";
        }
    }
}
