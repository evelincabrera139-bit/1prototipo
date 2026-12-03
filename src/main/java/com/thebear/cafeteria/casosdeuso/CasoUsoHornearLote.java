package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.prototipo.PanDulce;
import com.thebear.cafeteria.prototipo.VitrinaPrototipos;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>CU-05 · Hornear un lote a partir de la pieza modelo</b> (Prototype).
 *
 * <p>La panadería clona la dona modelo para producir el lote de la mañana y
 * personaliza una pieza para un pedido especial, sin afectar al resto.</p>
 */
public class CasoUsoHornearLote implements CasoDeUso {

    /**
     * Crea una instancia de {@code CasoUsoHornearLote}.
     */
    public CasoUsoHornearLote() {
        // Sin estado inicial que configurar.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-05 Hornear un lote a partir de la pieza modelo";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Prototype";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();
        VitrinaPrototipos vitrina = VitrinaPrototipos.conSurtidoDeLaCasa();
        bitacora.add("Modelos en vitrina: " + vitrina.obtenerClaves());

        // 1. Clonar el modelo 4 veces.
        List<PanDulce> lote = vitrina.hornearLote("dona-glaseada", 4);
        bitacora.add("Lote horneado: " + lote.size() + " donas");

        // 2. Personalizar SOLO una pieza (pedido de cumpleaños).
        PanDulce especial = lote.get(0);
        especial.cambiarNombre("Dona de cumpleaños");
        especial.obtenerDecoracion().cambiarCobertura("glaseado de chocolate");
        especial.agregarIngrediente("Velita de azúcar");
        bitacora.add("Pieza especial: " + especial);

        // 3. Comprobar que las demás y el modelo siguen intactos (copia profunda).
        bitacora.add("Otra pieza del lote: " + lote.get(1));
        bitacora.add("Nueva pieza desde el modelo: " + vitrina.obtenerPieza("dona-glaseada"));
        return bitacora;
    }
}
