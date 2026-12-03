package com.thebear.cafeteria.prototipo;

/**
 * <b>Prototipo</b>: contrato de todo objeto que sabe clonarse a sí mismo.
 *
 * <p>Se prefiere esta interfaz propia en lugar de {@link Cloneable} porque
 * es explícita, tipada con genéricos y no depende de {@code Object.clone()},
 * que hace copias superficiales y lanza excepciones verificadas.</p>
 *
 * @param <T> tipo del objeto que se clona
 */
public interface Prototipo<T> {

    /**
     * Crea una copia <b>profunda</b> e independiente del objeto.
     *
     * @return el clon
     */
    T clonar();
}
