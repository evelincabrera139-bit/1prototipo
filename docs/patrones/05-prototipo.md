# Prototype (Prototipo)

> Patrón creacional · Caso de uso: **CU-05 Hornear un lote a partir de la pieza modelo** · Paquete: `com.thebear.cafeteria.prototipo`

![Un lote de croissants: copias idénticas de una pieza modelo.](../infografia/fotos/prototipo-lote.jpg)
*Un lote de croissants: copias idénticas de una pieza modelo. Foto: Anna Shvets (Pexels License), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

Especifica los tipos de objetos a crear por medio de una **instancia prototípica** y crea nuevos objetos **copiando (clonando)** este prototipo.

## 2. Problema en la Cafetería The Bear

Configurar una pieza de pan (receta, gramaje, minutos de horneado, decoración) es costoso. Para un lote de 24 donas no se quiere repetir la configuración 24 veces; además, personalizar una pieza **no debe** alterar a las demás.

## 3. Solución aplicada

`PanDulce` implementa `Prototipo<PanDulce>` con un **constructor de copia profunda** (duplica la lista de ingredientes y clona la `Decoracion`). `VitrinaPrototipos` guarda las piezas modelo y hornea lotes clonándolas.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Prototipo | `Prototipo<T>`, `PanDulce` | Declara `clonar()`. |
| Prototipos concretos | `Croissant`, `Concha`, `Dona`, `Decoracion` | Se clonan a sí mismos. |
| Registro de prototipos | `VitrinaPrototipos` | Guarda modelos por clave y entrega clones. |
| Cliente | `CasoUsoHornearLote` | Pide piezas a la vitrina. |

## 5. Diagrama de clases UML

![Diagrama UML de Prototype](../uml/diagrama-clases.svg)

Fuente PlantUML: [`docs/uml/diagrama-clases.puml`](../uml/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
protected PanDulce(PanDulce original) {
    this.nombre = original.nombre;
    this.precio = original.precio;                               // BigDecimal es inmutable
    this.gramos = original.gramos;
    this.minutosHorneado = original.minutosHorneado;
    this.ingredientes = new ArrayList<>(original.ingredientes);  // copia de la lista
    this.decoracion = original.decoracion.clonar();              // copia del objeto
}

@Override
public Dona clonar() {
    return new Dona(this);
}
```

## 7. Ventajas

- Crea objetos ya configurados sin conocer su clase concreta.
- Evita repetir inicializaciones costosas.
- Se agregan productos en tiempo de ejecución (registrar un modelo de temporada).

## 8. Desventajas

- La copia profunda debe implementarse con cuidado (referencias compartidas = errores sutiles).
- Objetos con referencias circulares son difíciles de clonar.

## 9. ¿Cuándo usarlo?

Cuando crear un objeto es costoso o complejo y ya existe uno parecido; cuando se necesitan muchas variantes de una configuración base (plantillas, piezas de juego, documentos).

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/prototipo/VitrinaPrototiposTest.java`](../../src/test/java/com/thebear/cafeteria/prototipo/VitrinaPrototiposTest.java)

## 11. Infografía

![Infografía de Prototype](../infografia_patron.png)

---
[← Volver al README](../../README.md)
