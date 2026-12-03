package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-05 (Prototype): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón y produce bitácora. */
    @Test
    public void elCasoDeUsoSeEjecuta() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Prototype", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** La pieza personalizada no altera al modelo ni al resto del lote. */
    @Test
    public void laPersonalizacionNoAfectaAlModelo() {
        List<String> bitacora = new CasoUsoHornearLote().ejecutar();
        assertTrue(bitacora.contains("Lote horneado: 4 donas"));
        String nueva = bitacora.get(bitacora.size() - 1);
        assertTrue(nueva.contains("glaseado de vainilla"));
        assertFalse(nueva.contains("chocolate"));
    }
}
