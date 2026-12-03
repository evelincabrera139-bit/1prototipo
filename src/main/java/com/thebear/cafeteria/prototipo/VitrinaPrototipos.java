package com.thebear.cafeteria.prototipo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <b>Registro de prototipos</b>: la vitrina de piezas modelo.
 *
 * <p>Guarda una pieza modelo por cada producto del menú de panadería. Para
 * hornear un lote, la vitrina clona el modelo las veces necesarias; el
 * cliente nunca usa {@code new Croissant(...)} directamente.</p>
 */
public class VitrinaPrototipos {

    /**
     * Crea una instancia de {@code VitrinaPrototipos}.
     */
    public VitrinaPrototipos() {
        // Sin estado inicial que configurar.
    }

    /** Piezas modelo registradas, por clave (orden de inserción). */
    private final Map<String, PanDulce> prototipos = new LinkedHashMap<>();

    /**
     * Registra (o reemplaza) una pieza modelo.
     *
     * @param clave     identificador, por ejemplo "croissant-clasico"
     * @param prototipo pieza modelo (se guarda una copia)
     * @throws IllegalArgumentException si la clave está vacía o el prototipo es nulo
     */
    public void registrar(String clave, PanDulce prototipo) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave del prototipo no puede estar vacía");
        }
        if (prototipo == null) {
            throw new IllegalArgumentException("El prototipo no puede ser nulo");
        }
        // Se guarda un CLON: si quien registró modifica después su objeto,
        // la pieza modelo de la vitrina no cambia.
        prototipos.put(clave, prototipo.clonar());
    }

    /**
     * Obtiene una pieza nueva clonada a partir del modelo.
     *
     * @param clave identificador del modelo
     * @return un clon independiente
     * @throws IllegalArgumentException si la clave no está registrada
     */
    public PanDulce obtenerPieza(String clave) {
        PanDulce modelo = prototipos.get(clave);
        if (modelo == null) {
            throw new IllegalArgumentException("No existe el prototipo: " + clave);
        }
        return modelo.clonar();
    }

    /**
     * Hornea un lote clonando el modelo {@code cantidad} veces.
     *
     * @param clave    identificador del modelo
     * @param cantidad número de piezas (mayor que cero)
     * @return lista de piezas independientes
     */
    public List<PanDulce> hornearLote(String clave, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del lote debe ser mayor que cero");
        }
        List<PanDulce> lote = new ArrayList<>(cantidad);
        for (int i = 0; i < cantidad; i++) {
            lote.add(obtenerPieza(clave));
        }
        return lote;
    }

    /**
     * Claves de los prototipos registrados.
     *
     * @return conjunto de solo lectura
     */
    public Set<String> obtenerClaves() {
        return Collections.unmodifiableSet(prototipos.keySet());
    }

    /**
     * Crea una vitrina con el surtido base de la Cafetería The Bear.
     *
     * @return vitrina con croissant, concha y dona registrados
     */
    public static VitrinaPrototipos conSurtidoDeLaCasa() {
        VitrinaPrototipos vitrina = new VitrinaPrototipos();
        vitrina.registrar("croissant-clasico", new Croissant("Croissant de mantequilla",
                new java.math.BigDecimal("42.00"), new Decoracion("barniz de huevo", "hojuelas de almendra")));
        vitrina.registrar("concha-vainilla", new Concha("Concha de vainilla",
                new java.math.BigDecimal("28.00"), new Decoracion("costra de vainilla", "azúcar")));
        vitrina.registrar("dona-glaseada", new Dona("Dona glaseada",
                new java.math.BigDecimal("32.00"), new Decoracion("glaseado de vainilla", "chispas de colores")));
        return vitrina;
    }
}
