package com.thebear.cafeteria.prototipo;

import java.util.Objects;

/**
 * Decoración de una pieza de pan (glaseado, cobertura y toppings).
 *
 * <p>Es un objeto <b>mutable</b> contenido dentro de cada pan. Por eso el
 * patrón Prototype debe copiarlo en profundidad: si el clon compartiera la
 * misma decoración que el original, al cambiar el glaseado de una dona se
 * cambiaría el de todas.</p>
 */
public class Decoracion implements Prototipo<Decoracion> {

    /** Tipo de glaseado o cobertura. */
    private String cobertura;

    /** Topping espolvoreado encima. */
    private String topping;

    /**
     * Crea una decoración.
     *
     * @param cobertura tipo de cobertura
     * @param topping   topping principal
     */
    public Decoracion(String cobertura, String topping) {
        this.cobertura = cobertura;
        this.topping = topping;
    }

    /**
     * Constructor de copia, base de la clonación profunda.
     *
     * @param original decoración a copiar
     */
    private Decoracion(Decoracion original) {
        this(original.cobertura, original.topping);
    }

    /** {@inheritDoc} */
    @Override
    public Decoracion clonar() {
        return new Decoracion(this);
    }

    /**
     * Obtiene la cobertura.
     *
     * @return cobertura actual
     */
    public String obtenerCobertura() {
        return cobertura;
    }

    /**
     * Cambia la cobertura.
     *
     * @param cobertura nueva cobertura
     */
    public void cambiarCobertura(String cobertura) {
        this.cobertura = cobertura;
    }

    /**
     * Obtiene el topping.
     *
     * @return topping actual
     */
    public String obtenerTopping() {
        return topping;
    }

    /**
     * Cambia el topping.
     *
     * @param topping nuevo topping
     */
    public void cambiarTopping(String topping) {
        this.topping = topping;
    }

    /**
     * Dos decoraciones son iguales si tienen la misma cobertura y topping.
     *
     * @param otro objeto a comparar
     * @return {@code true} si son equivalentes
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Decoracion otra)) {
            return false;
        }
        return Objects.equals(cobertura, otra.cobertura) && Objects.equals(topping, otra.topping);
    }

    /**
     * Código hash coherente con {@link #equals(Object)}.
     *
     * @return código hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(cobertura, topping);
    }

    /**
     * Texto legible de la decoración.
     *
     * @return por ejemplo "glaseado de vainilla con chispas"
     */
    @Override
    public String toString() {
        return cobertura + " con " + topping;
    }
}
