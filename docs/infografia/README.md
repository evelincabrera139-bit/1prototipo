# Infografía del patrón Prototype

La infografía final es **[`docs/infografia_patron.png`](../infografia_patron.png)** (imagen PNG de 1200 px de ancho).
Sigue la composición de la **infografía de referencia** de la actividad, adaptada al caso de uso de la
Cafetería The Bear y con **fotografías reales** de la panadería en lugar de ilustraciones:

| Sección | Contenido |
|---------|-----------|
| Encabezado y **Objetivo** | "5. Prototype · Patrón Creacional" y para qué sirve |
| **¿Qué es?** | Definición del patrón |
| **Problema** / **Solución** | Configurar cada pieza desde cero vs. clonar la pieza modelo |
| **Diagrama UML (simplificado)** | `Prototipo<T>` → `PanDulce` → `Croissant`, `Concha`, `Dona` |
| **¿Cuándo usarlo?** | Situaciones en las que conviene |
| **Implementación en Java** y **Paso a paso** | Código real del proyecto y los 5 pasos para aplicarlo (**funcionamiento**) |
| **Ventajas** y **Limitaciones** | Beneficios y riesgos del patrón |
| **Ejemplo práctico** | Clonación de un croissant en la vitrina: código, uso, salida real de consola y tabla de copia profunda/superficial |
| **Aplicaciones reales** y **En resumen** | Usos en la cafetería y la "ecuación" del patrón |

![Infografía Prototype](../infografia_patron.png)

## Cómo se genera

```bash
python3 docs/infografia/fuentes/generar_infografias.py
```

- `fuentes/generar_infografias.py`: contiene los textos y el diseño; arma el póster en HTML y lo captura como PNG con Chrome sin interfaz.
- `fuentes/contenido.json`: créditos de las fotografías (autor, licencia y fuente).
- `fotos/`: fotografías reales usadas, con autor y licencia en [`fotos/CREDITOS.md`](fotos/CREDITOS.md).

Requisitos para regenerarla: Python 3 con Pillow y Google Chrome o Chromium. No se necesita internet.
