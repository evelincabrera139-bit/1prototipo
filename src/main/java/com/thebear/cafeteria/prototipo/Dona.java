package com.thebear.cafeteria.prototipo;

import java.math.BigDecimal;
import java.util.List;

/**
 * <b>Prototipo concreto</b>: dona frita y glaseada.
 */
public class Dona extends PanDulce {

    /**
     * Crea la dona modelo.
     *
     * @param nombre     nombre comercial
     * @param precio     precio unitario
     * @param decoracion glaseado y topping
     */
    public Dona(String nombre, BigDecimal precio, Decoracion decoracion) {
        super(nombre, precio, 70, 3,
                List.of("Harina", "Leche", "Huevo", "Azúcar", "Levadura", "Aceite para freír"),
                decoracion);
    }

    /**
     * Constructor de copia privado, usado por {@link #clonar()}.
     *
     * @param original dona a copiar
     */
    private Dona(Dona original) {
        super(original);
    }

    /** {@inheritDoc} */
    @Override
    public Dona clonar() {
        return new Dona(this);
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerFamilia() {
        return "Masa frita";
    }
}
