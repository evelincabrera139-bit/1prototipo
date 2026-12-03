package com.thebear.cafeteria.prototipo;

import java.math.BigDecimal;
import java.util.List;

/**
 * <b>Prototipo concreto</b>: croissant de mantequilla (hojaldre).
 */
public class Croissant extends PanDulce {

    /**
     * Crea el croissant modelo.
     *
     * @param nombre     nombre comercial
     * @param precio     precio unitario
     * @param decoracion decoración
     */
    public Croissant(String nombre, BigDecimal precio, Decoracion decoracion) {
        super(nombre, precio, 80, 18,
                List.of("Harina", "Mantequilla", "Levadura", "Leche", "Azúcar", "Sal"),
                decoracion);
    }

    /**
     * Constructor de copia privado, usado por {@link #clonar()}.
     *
     * @param original croissant a copiar
     */
    private Croissant(Croissant original) {
        super(original);
    }

    /** {@inheritDoc} */
    @Override
    public Croissant clonar() {
        return new Croissant(this);
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerFamilia() {
        return "Hojaldre";
    }
}
