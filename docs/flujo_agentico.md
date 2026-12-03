# Flujo de trabajo asistido (flujo agéntico) · Patrón Prototype

Este documento describe **cómo se construyó** el caso de uso CU-05 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, probar y documentar un caso de uso del proyecto personal **Cafetería The Bear** que aplique el
patrón **Prototype (GoF)**: crear piezas de pan dulce copiando un prototipo previamente configurado, sin que el
cliente dependa de las clases concretas, y cumpliendo los criterios de aceptación de la actividad:

| Criterio | Cómo se cumple |
|----------|----------------|
| Clonar mediante una interfaz o método de copia explícito | Interfaz `Prototipo<T>` con `clonar()` y constructores de copia; no se usa `Object.clone()` |
| La copia conserva los valores; modificarla no cambia el original; estado mutable anidado | Constructor de copia de `PanDulce`: duplica `ingredientes` y clona `Decoracion` |
| Pruebas de copia, independencia y atributos relevantes | `CriteriosAceptacionPrototypeTest` (12 pruebas, CA1 a CA5) + `VitrinaPrototiposTest` |
| README con copia profunda/superficial y cuándo usar Prototype | Secciones 3 y 4 del [README](../README.md) |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Prototype (GoF) | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, UML, infografía con **fotografías reales** en **formato imagen** | Equipo (humano) |
| Proyecto base: carpeta `05-prototipo` de los patrones creacionales separados | Iteración anterior del mismo flujo |
| Fotografías de licencia libre (Pexels, Unsplash, Wikimedia Commons) | Repositorios públicos que documentan la licencia de cada foto |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Traducir la temática en el caso de uso CU-05, con actores, flujos y criterios | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar clases con los **roles del patrón** y la secuencia del caso de uso | Arquitecto UML | `docs/uml/*.puml` + PNG/SVG | Existen los `.puml` de clases y secuencia y sus exportaciones |
| 3 | Implementar el código en Java 17 con nombres en español y Javadoc | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` (0 advertencias) |
| 4 | Escribir pruebas para cada criterio de aceptación | Tester QA | `src/test/java/…` | 23/23 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La demostración imprime el lote clonado |
| 8 | **Revisión humana** de lo generado (ver sección 6) | Equipo | Lista de verificación firmada | Aprobación del equipo |

Además, en la versión integrada del proyecto un **agente revisor independiente** (que no escribió el código)
auditó los 5 patrones; dos de sus hallazgos afectaron a este patrón y ya están corregidos:
`VitrinaPrototipos.registrar()` ahora guarda un **clon** del modelo y rechaza prototipos nulos.

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de los agentes de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| Subagente revisor independiente | Auditoría del código y la documentación (en el proyecto integrado) |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml`) | Descripción oficial de los diagramas UML |
| Graphviz + Python | Exportación PNG/SVG de los diagramas (equivalente a los `.puml`, ver [`uml/README.md`](uml/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG a partir de un póster HTML |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/prototipo/` | `Prototipo`, `PanDulce`, `Croissant`, `Concha`, `Dona`, `Decoracion`, `VitrinaPrototipos` |
| `src/main/java/com/thebear/cafeteria/casosdeuso/` | `CasoDeUso`, `CasoUsoHornearLote` (CU-05) |
| `src/test/java/…/prototipo/CriteriosAceptacionPrototypeTest.java` | Pruebas de los criterios CA1 a CA5 |
| `src/test/java/…/prototipo/VitrinaPrototiposTest.java` | Pruebas del registro de prototipos |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.puml` / `.png` / `.svg` | Diagrama de clases con los roles del patrón |
| `docs/uml/diagrama-secuencia.puml` / `.png` / `.svg` | Diagrama de secuencia de CU-05 |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/05-prototipo.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"** cuando el asistente preguntó por ella.
- Pidió que las infografías usaran **fotografías reales** y luego que se entregaran **en formato imagen**.
- Pidió **separar los patrones en carpetas** independientes y quitar la sección de publicación en GitHub.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Entregó los criterios de aceptación de esta actividad, que dieron origen a `CriteriosAceptacionPrototypeTest`.
- Entregó la **infografía de referencia** de la actividad y pidió **conservar la infografía original** del proyecto,
  agregando solo la información de la referencia (objetivo, listas de problema/solución, paso a paso,
  resultado en consola, aplicaciones reales y resumen).

Antes de entregar, un integrante del equipo debe completar esta lista **ejecutando y leyendo** el proyecto
(no basta con confiar en el reporte automático):

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 23 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☐ |
| 2 | La demostración muestra que la pieza personalizada no altera a las demás | `./scripts/ejecutar.sh` | ☐ |
| 3 | Entiende y puede explicar qué atributos se copian en profundidad y por qué | README, sección 3 | ☐ |
| 4 | El diagrama de clases muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.png` vs. `src/main/java` | ☐ |
| 5 | El diagrama de secuencia corresponde al flujo de `CasoUsoHornearLote` | `docs/uml/diagrama-secuencia.png` | ☐ |
| 6 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☐ |
| 7 | Nombres, variables y mensajes están en español | Revisión de `src/` | ☐ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☐ |

**Revisó:** ______________________ **Fecha:** ____________ **Observaciones:** ______________________________
