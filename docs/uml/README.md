# Diagramas UML · Patrón Prototype

Las **fuentes oficiales** son los archivos PlantUML (`.puml`) de esta carpeta. Junto a cada uno está su
exportación en **PNG** y **SVG**.

| Diagrama | Tipo UML | Fuente PlantUML | Exportación |
|----------|----------|-----------------|-------------|
| Roles del patrón Prototype | **Clases** | [`diagrama-clases.puml`](diagrama-clases.puml) | [PNG](diagrama-clases.png) · [SVG](diagrama-clases.svg) |
| CU-05 Hornear un lote a partir de la pieza modelo | **Secuencia** | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) | [PNG](diagrama-secuencia.png) · [SVG](diagrama-secuencia.svg) |
| Actor y caso de uso | Casos de uso | [`diagrama-casos-de-uso.puml`](diagrama-casos-de-uso.puml) | [PNG](diagrama-casos-de-uso.png) · [SVG](diagrama-casos-de-uso.svg) |
| Paquetes del proyecto | Paquetes | [`diagrama-paquetes.puml`](diagrama-paquetes.puml) | [PNG](diagrama-paquetes.png) · [SVG](diagrama-paquetes.svg) |

## Cómo regenerar las exportaciones

```bash
./scripts/generar-diagramas.sh
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para
  clases, paquetes y casos de uso, y un script de Python para la secuencia. Así se generaron las imágenes
  incluidas, porque en el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido
  (clases, roles, relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code** también se pueden ver y exportar con la extensión *PlantUML* (jebbs.plantuml):
  abrir el `.puml` → `Alt+D` para la vista previa → *Export Current Diagram*.

## Roles del patrón en el diagrama de clases

| Estereotipo | Clase | Rol GoF |
|-------------|-------|---------|
| `«Prototype»` | `Prototipo<T>` | Interfaz que declara el método de copia `clonar()` |
| `«Prototipo»` | `PanDulce` | Prototipo abstracto con el **constructor de copia profunda** |
| `«PrototipoConcreto»` | `Croissant`, `Concha`, `Dona`, `Decoracion` | Implementan `clonar()` |
| `«Registro de prototipos»` | `VitrinaPrototipos` | Guarda modelos configurados y entrega clones |
| `«Cliente»` | `CasoUsoHornearLote` | Pide piezas sin conocer la clase concreta |

## Diagrama de clases

![Diagrama de clases](diagrama-clases.png)

## Diagrama de secuencia

![Diagrama de secuencia](diagrama-secuencia.png)

## Casos de uso y paquetes

| | |
|---|---|
| ![Casos de uso](diagrama-casos-de-uso.png) | ![Paquetes](diagrama-paquetes.png) |
