# ☕ Cafetería The Bear — Patrón Prototype (GoF)

![Charola de panes idénticos entrando al anaquel](docs/infografia/fotos/prototipo-lote.jpg)
<sub>Foto: Anna Shvets (Pexels License). Créditos completos en [`docs/infografia/fotos/CREDITOS.md`](docs/infografia/fotos/CREDITOS.md).</sub>

Caso de uso del proyecto personal **Cafetería The Bear** que aplica el patrón creacional **Prototype**:
la panadería crea nuevas piezas de pan dulce **copiando un prototipo previamente configurado**, sin que el
cliente conozca ni dependa de las clases concretas (`Croissant`, `Concha`, `Dona`).

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [¿Qué se copia en profundidad y qué de forma superficial?](#3-qué-se-copia-en-profundidad-y-qué-de-forma-superficial)
4. [¿Cuándo conviene Prototype?](#4-cuándo-conviene-prototype)
5. [Estructura de carpetas](#5-estructura-de-carpetas)
6. [Requisitos](#6-requisitos)
7. [Instrucciones para ejecutar](#7-instrucciones-para-ejecutar)
8. [Pruebas: comando y resultado](#8-pruebas-comando-y-resultado)
9. [UML, infografía y flujo agéntico](#9-uml-infografía-y-flujo-agéntico)

---

## 1. Problema y caso de uso

**Problema.** Configurar una pieza de pan es costoso: receta (lista de ingredientes), gramaje, minutos de
horneado, precio y decoración (cobertura y topping). Para hornear un lote de donas no se quiere repetir toda
esa configuración pieza por pieza, y **personalizar una pieza** (por ejemplo, una dona de cumpleaños) **no debe
alterar** al modelo ni a las demás piezas del lote.

**Caso de uso CU-05 · Hornear un lote a partir de la pieza modelo**

| Elemento | Descripción |
|----------|-------------|
| Actor | Panadero |
| Precondición | La vitrina tiene registradas las piezas modelo: `croissant-clasico`, `concha-vainilla`, `dona-glaseada` |
| Flujo principal | 1) El panadero pide a la vitrina un lote de 4 donas. 2) La vitrina **clona** la dona modelo 4 veces. 3) Personaliza solo la primera pieza (nombre, cobertura de chocolate, velita). 4) Comprueba que el resto del lote y el modelo siguen intactos. |
| Flujos alternos | Clave inexistente → error; lote de 0 piezas → error; prototipo nulo → error |
| Resultado | 4 piezas independientes; el modelo no cambia |

Clase del caso de uso: [`CasoUsoHornearLote`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoHornearLote.java).
Especificación completa: [`flujo-agentico/especificacion-casos-de-uso.md`](flujo-agentico/especificacion-casos-de-uso.md).

## 2. Patrón aplicado

**Prototype (GoF):** especifica los tipos de objetos a crear por medio de una **instancia prototípica** y crea
nuevos objetos **copiando (clonando)** ese prototipo.

| Rol GoF | Clase | Responsabilidad |
|---------|-------|-----------------|
| Prototype (interfaz de copia) | [`Prototipo<T>`](src/main/java/com/thebear/cafeteria/prototipo/Prototipo.java) | Declara el método de copia explícito `T clonar()` |
| Prototipo (abstracto) | [`PanDulce`](src/main/java/com/thebear/cafeteria/prototipo/PanDulce.java) | Contiene el estado y el **constructor de copia profunda** |
| PrototipoConcreto | `Croissant`, `Concha`, `Dona` | Implementan `clonar()` con `new Dona(this)` |
| PrototipoConcreto anidado | [`Decoracion`](src/main/java/com/thebear/cafeteria/prototipo/Decoracion.java) | Estado mutable dentro de cada pieza; también se clona |
| Registro de prototipos | [`VitrinaPrototipos`](src/main/java/com/thebear/cafeteria/prototipo/VitrinaPrototipos.java) | Guarda un clon de cada modelo por clave y entrega clones |
| Cliente | [`CasoUsoHornearLote`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoHornearLote.java) | Pide piezas por clave; solo conoce `PanDulce` y la vitrina |

**Decisiones de diseño**

- Se usa una **interfaz propia** `Prototipo<T>` en lugar de `Cloneable`/`Object.clone()`: es explícita, tipada,
  no lanza excepciones verificadas y obliga a decidir qué se copia en profundidad.
- Cada clase concreta tiene un **constructor de copia privado** y `clonar()` devuelve su propio tipo
  (`Dona clonar()`), sin conversiones.
- El cliente **no se acopla** a las clases concretas: pide `vitrina.obtenerPieza("dona-glaseada")` y recibe un
  `PanDulce`. Un prototipo de una clase nueva (por ejemplo, un rol de canela) se registra y se clona sin cambiar
  ni la vitrina ni el cliente (lo comprueba la prueba `ca4_admitePrototiposDeClasesNuevasSinCambiarElCliente`).
- `registrar()` guarda un **clon** del modelo: si después se modifica el objeto original, la vitrina no cambia.

```java
protected PanDulce(PanDulce original) {                          // constructor de copia
    this.nombre = original.nombre;                               // String: inmutable
    this.precio = original.precio;                               // BigDecimal: inmutable
    this.gramos = original.gramos;                               // int: por valor
    this.minutosHorneado = original.minutosHorneado;             // int: por valor
    this.ingredientes = new ArrayList<>(original.ingredientes);  // lista: COPIA PROFUNDA
    this.decoracion = original.decoracion.clonar();              // objeto: COPIA PROFUNDA
}

@Override
public Dona clonar() {
    return new Dona(this);
}
```

## 3. ¿Qué se copia en profundidad y qué de forma superficial?

| Atributo de `PanDulce` | Tipo de copia | Motivo |
|------------------------|---------------|--------|
| `nombre` (`String`) | **Superficial** (se comparte la referencia) | `String` es inmutable: compartirlo es seguro |
| `precio` (`BigDecimal`) | **Superficial** | `BigDecimal` es inmutable; `cambiarPrecio()` **reasigna** el campo, no modifica el objeto |
| `gramos`, `minutosHorneado` (`int`) | Por valor | Los primitivos siempre se copian |
| `ingredientes` (`List<String>`) | **Profunda**: `new ArrayList<>(…)` | La lista es mutable; si se compartiera, agregar un ingrediente a una pieza lo agregaría a todas. Los `String` de adentro se comparten porque son inmutables |
| `decoracion` (`Decoracion`) | **Profunda**: `decoracion.clonar()` | Es un objeto mutable anidado (cobertura y topping); si se compartiera, cambiar el glaseado de una dona cambiaría el de todas |

Regla aplicada: **todo lo mutable se copia en profundidad; lo inmutable se comparte**. Las pruebas `ca3_*` y
`ca5_*` comprueban ambas partes (independencia de lo mutable y que compartir lo inmutable es seguro).

## 4. ¿Cuándo conviene Prototype?

**Conviene cuando:**

- Crear o **configurar** un objeto es costoso y ya existe uno parecido (aquí: la receta completa de cada pieza).
- Se necesitan **muchas variantes** de una configuración base que luego se personalizan (lotes, plantillas,
  documentos, piezas de un videojuego).
- El cliente **no debe conocer** las clases concretas, o las clases se agregan **en tiempo de ejecución**
  (registrar un pan de temporada sin tocar el código del cliente).
- Se quiere evitar una jerarquía de fábricas paralela a la jerarquía de productos.

**No conviene cuando:**

- Los objetos son simples y baratos de crear con `new` o con un Builder.
- El objeto tiene muchas referencias cruzadas o **circulares**, porque la copia profunda se vuelve difícil.
- No se puede garantizar que cada subclase implemente bien su `clonar()` (una copia incompleta comparte
  estado sin que se note; por eso este proyecto lo prueba).

## 5. Estructura de carpetas

```text
prototype-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← proyecto Maven (Java 17, JUnit 4)
├── .gitignore / .gitattributes
├── lib/                               ← junit-4.13.2.jar y hamcrest-core-1.3.jar (pruebas sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila con -Xlint:all -Werror
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los diagramas UML a PNG/SVG
│   └── comun.sh                       ← variables compartidas
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java    ← punto de entrada (main)
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java          ← contrato de los casos de uso
│   │   │   └── CasoUsoHornearLote.java ← CU-05 (Cliente del patrón)
│   │   ├── prototipo/                  ← PATRÓN PROTOTYPE
│   │   │   ├── Prototipo.java          ←   interfaz de copia: clonar()
│   │   │   ├── PanDulce.java           ←   prototipo abstracto + constructor de copia profunda
│   │   │   ├── Croissant.java, Concha.java, Dona.java  ← prototipos concretos
│   │   │   ├── Decoracion.java         ←   estado mutable anidado (también se clona)
│   │   │   └── VitrinaPrototipos.java  ←   registro de prototipos
│   │   └── util/Moneda.java            ← dinero con BigDecimal
│   └── test/java/com/thebear/cafeteria/
│       ├── prototipo/
│       │   ├── CriteriosAceptacionPrototypeTest.java  ← criterios CA1 a CA5
│       │   └── VitrinaPrototiposTest.java             ← registro y lotes
│       └── casosdeuso/CasosDeUsoTest.java              ← integración del caso de uso
├── docs/
│   ├── flujo_agentico.md              ← objetivo, entradas, pasos, herramientas, archivos y validación humana
│   ├── infografia_patron.png          ← INFOGRAFÍA del patrón (imagen)
│   ├── infografia/                    ← fotos reales + créditos y generador de la infografía
│   ├── uml/
│   │   ├── diagrama-clases.puml       ← clases con los roles del patrón (fuente PlantUML)
│   │   ├── diagrama-clases.png / .svg
│   │   ├── diagrama-secuencia.puml    ← secuencia de CU-05 (fuente PlantUML)
│   │   ├── diagrama-secuencia.png / .svg
│   │   ├── diagrama-casos-de-uso.*, diagrama-paquetes.*
│   │   ├── exportacion/               ← fuentes Graphviz/Python equivalentes para exportar sin PlantUML
│   │   └── README.md
│   └── patrones/05-prototipo.md       ← guía del patrón
└── flujo-agentico/
    ├── README.md                      ← diagrama del flujo y cómo ejecutarlo
    ├── especificacion-casos-de-uso.md ← entregable del Analista
    ├── agentes/                       ← definición de los 6 agentes
    ├── orquestador.sh                 ← 7 compuertas de calidad
    ├── instalar-agentes.sh
    └── reportes/reporte-ejecucion.md  ← evidencia de la última ejecución
```

## 6. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para regenerar diagramas: **PlantUML**, o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 7. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

### Resultado esperado

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Prototype
==============================================

▶ CU-05 Hornear un lote a partir de la pieza modelo  [Prototype]
----------------------------------------------
  Modelos en vitrina: [croissant-clasico, concha-vainilla, dona-glaseada]
  Lote horneado: 4 donas
  Pieza especial: Dona de cumpleaños [Masa frita] 70 g, glaseado de chocolate con chispas de colores - $32.00 MXN
  Otra pieza del lote: Dona glaseada [Masa frita] 70 g, glaseado de vainilla con chispas de colores - $32.00 MXN
  Nueva pieza desde el modelo: Dona glaseada [Masa frita] 70 g, glaseado de vainilla con chispas de colores - $32.00 MXN
```

La pieza especial cambió a chocolate; la otra pieza del lote y una pieza nueva del modelo siguen con vainilla.

## 8. Pruebas: comando y resultado

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

Resultado:

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
.......................
Time: 0.082

OK (23 tests)
```

**Trazabilidad de los criterios de aceptación** (todas en
[`CriteriosAceptacionPrototypeTest`](src/test/java/com/thebear/cafeteria/prototipo/CriteriosAceptacionPrototypeTest.java)):

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Clonar mediante una interfaz o método de copia explícito | `ca1_laCopiaSeDeclaraEnUnaInterfazExplicita`, `ca1_clonarPorLaInterfazDevuelveOtroObjetoDeLaMismaClase` |
| **CA2** · La copia conserva los valores requeridos | `ca2_laCopiaConservaLosValores` |
| **CA3** · Modificar la copia no cambia el original; estado mutable anidado | `ca3_modificarLaCopiaNoCambiaElOriginal`, `ca3_laListaDeIngredientesEsIndependiente`, `ca3_laDecoracionAnidadaEsIndependiente`, `ca3_modificarElOriginalNoCambiaLasCopias` |
| **CA4** · El cliente no se acopla a la clase concreta | `ca4_elClienteTrabajaConLaAbstraccion`, `ca4_admitePrototiposDeClasesNuevasSinCambiarElCliente` |
| **CA5** · Comportamiento de los atributos relevantes (profunda vs. superficial) | `ca5_losInmutablesSeCompartenDeFormaSegura`, `ca5_lasPiezasDeUnLoteSonIndependientes`, `ca5_laListaExpuestaEsDeSoloLectura` |

Además: [`VitrinaPrototiposTest`](src/test/java/com/thebear/cafeteria/prototipo/VitrinaPrototiposTest.java)
(9 pruebas del registro de prototipos) y
[`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas del caso de uso completo).

El flujo completo (compilación, pruebas, Javadoc sin avisos, diagramas, documentación y demostración) se
comprueba con `./flujo-agentico/orquestador.sh`; su último resultado está en
[`flujo-agentico/reportes/reporte-ejecucion.md`](flujo-agentico/reportes/reporte-ejecucion.md).

## 9. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): fuentes PlantUML (`.puml`) y exportaciones PNG/SVG.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-05) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.png) | ![Secuencia](docs/uml/diagrama-secuencia.png) |

- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  qué se copia en profundidad, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/05-prototipo.md`](docs/patrones/05-prototipo.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
