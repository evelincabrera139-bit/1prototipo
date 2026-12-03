package com.thebear.cafeteria.prototipo;

import java.math.BigDecimal;
import java.util.List;

/**
 * <b>Prototipo concreto</b>: concha, pan dulce mexicano de masa enriquecida.
 */
public class Concha extends PanDulce {

    /**
     * Crea la concha modelo.
     *
     * @param nombre     nombre comercial
     * @param precio     precio unitario
     * @param decoracion decoración (costra de vainilla o chocolate)
     */
    public Concha(String nombre, BigDecimal precio, Decoracion decoracion) {
        super(nombre, precio, 90, 15,
                List.of("Harina", "Huevo", "Mantequilla", "Azúcar", "Levadura", "Vainilla"),
                decoracion);
    }

    /**
     * Constructor de copia privado, usado por {@link #clonar()}.
     *
     * @param original concha a copiar
     */
    private Concha(Concha original) {
        super(original);
    }

    /** {@inheritDoc} */
    @Override
    public Concha clonar() {
        return new Concha(this);
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerFamilia() {
        return "Pan de levadura enriquecido";
    }
}
