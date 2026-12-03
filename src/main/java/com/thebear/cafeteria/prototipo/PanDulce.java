package com.thebear.cafeteria.prototipo;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * <h2>Patrón Prototype — Panadería de la casa</h2>
 *
 * <p><b>Prototipo abstracto.</b> Configurar una pieza de pan es costoso:
 * receta, gramajes, decoración y tiempo de horneado. En lugar de rehacer
 * esa configuración por cada pieza del lote, la panadería tiene una
 * <i>pieza modelo</i> en la vitrina y la <b>clona</b> tantas veces como
 * sea necesario.</p>
 *
 * <p>La copia es <b>profunda</b>: la lista de ingredientes y la
 * {@link Decoracion} se duplican, de modo que modificar un clon nunca
 * altera al prototipo ni a los demás clones.</p>
 */
public abstract class PanDulce implements Prototipo<PanDulce> {

    /** Nombre comercial de la pieza. */
    private String nombre;
    /** Precio unitario. */
    private BigDecimal precio;
    /** Gramos de masa por pieza. */
    private int gramos;
    /** Minutos de horneado. */
    private int minutosHorneado;
    /** Ingredientes de la receta (lista mutable, se copia al clonar). */
    private final List<String> ingredientes;
    /** Decoración de la pieza (objeto mutable, se clona al clonar). */
    private Decoracion decoracion;

    /**
     * Crea un pan dulce modelo.
     *
     * @param nombre          nombre comercial
     * @param precio          precio unitario
     * @param gramos          gramos de masa
     * @param minutosHorneado minutos en el horno
     * @param ingredientes    ingredientes de la receta
     * @param decoracion      decoración de la pieza
     */
    protected PanDulce(String nombre, BigDecimal precio, int gramos, int minutosHorneado,
                       List<String> ingredientes, Decoracion decoracion) {
        this.nombre = Objects.requireNonNull(nombre);
        this.precio = Moneda.redondear(Objects.requireNonNull(precio));
        this.gramos = gramos;
        this.minutosHorneado = minutosHorneado;
        this.ingredientes = new ArrayList<>(ingredientes);
        this.decoracion = Objects.requireNonNull(decoracion);
    }

    /**
     * <b>Constructor de copia</b>: realiza la copia profunda que usan las
     * subclases en su método {@link #clonar()}.
     *
     * @param original pieza a copiar
     */
    protected PanDulce(PanDulce original) {
        this.nombre = original.nombre;
        this.precio = original.precio;          // BigDecimal es inmutable: se puede compartir
        this.gramos = original.gramos;
        this.minutosHorneado = original.minutosHorneado;
        this.ingredientes = new ArrayList<>(original.ingredientes); // copia de la lista
        this.decoracion = original.decoracion.clonar();             // copia del objeto
    }

    /**
     * Tipo de pan (lo define cada subclase), útil para la bitácora.
     *
     * @return por ejemplo "Hojaldre"
     */
    public abstract String obtenerFamilia();

    /**
     * Obtiene el nombre.
     *
     * @return nombre comercial
     */
    public String obtenerNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre (por ejemplo, para una edición de temporada).
     *
     * @param nombre nuevo nombre
     */
    public void cambiarNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el precio.
     *
     * @return precio unitario
     */
    public BigDecimal obtenerPrecio() {
        return precio;
    }

    /**
     * Cambia el precio.
     *
     * @param precio nuevo precio
     */
    public void cambiarPrecio(BigDecimal precio) {
        this.precio = Moneda.redondear(precio);
    }

    /**
     * Obtiene los gramos de masa.
     *
     * @return gramos por pieza
     */
    public int obtenerGramos() {
        return gramos;
    }

    /**
     * Obtiene los minutos de horneado.
     *
     * @return minutos en el horno
     */
    public int obtenerMinutosHorneado() {
        return minutosHorneado;
    }

    /**
     * Devuelve los ingredientes.
     *
     * @return vista de solo lectura de los ingredientes
     */
    public List<String> obtenerIngredientes() {
        return Collections.unmodifiableList(ingredientes);
    }

    /**
     * Agrega un ingrediente a <i>esta</i> pieza solamente.
     *
     * @param ingrediente ingrediente extra
     */
    public void agregarIngrediente(String ingrediente) {
        ingredientes.add(ingrediente);
    }

    /**
     * Obtiene la decoración (objeto mutable propio de esta pieza).
     *
     * @return decoración
     */
    public Decoracion obtenerDecoracion() {
        return decoracion;
    }

    /**
     * Texto legible de la pieza.
     *
     * @return descripción con familia, nombre, decoración y precio
     */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s [%s] %d g, %s - %s", nombre, obtenerFamilia(), gramos,
                decoracion, Moneda.formatear(precio));
    }
}
