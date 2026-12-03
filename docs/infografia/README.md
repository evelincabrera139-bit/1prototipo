# Infografía del patrón Prototype

La infografía final es **[`docs/infografia_patron.png`](../infografia_patron.png)** (imagen PNG de 1200 px de ancho).
Contiene:

- **Definición** conceptual del patrón (GoF).
- **Funcionamiento** en 5 pasos: configurar, registrar, clonar, copiar en profundidad y personalizar.
- Tabla de **qué se copia en profundidad y qué de forma superficial**.
- Analogía en la cafetería con **fotografías reales**, problema y solución, participantes y diagrama de clases.
- **Ventajas**, **limitaciones**, código clave y **cuándo usarlo**.

![Infografía Prototype](../infografia_patron.png)

## Cómo se genera

```bash
python3 docs/infografia/fuentes/generar_infografias.py
```

- `fuentes/contenido.json`: todos los textos de la infografía y los créditos de las fotos.
- `fuentes/generar_infografias.py`: arma el póster en HTML y lo captura como PNG con Chrome sin interfaz.
- `fotos/`: fotografías reales usadas, con autor y licencia en [`fotos/CREDITOS.md`](fotos/CREDITOS.md).

Requisitos para regenerarla: Python 3 con Pillow y Google Chrome o Chromium. No se necesita internet.
