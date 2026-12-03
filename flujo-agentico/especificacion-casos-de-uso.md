# Especificación del caso de uso — Cafetería The Bear · Prototype

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Atiende clientes que comen **en mesa** o piden **para llevar**.
El sistema modela la operación diaria para poner en práctica el patrón de diseño creacional **Prototype**.

### Actores

| Actor | Descripción |
|-------|-------------|
| Panadero | Hornea los lotes de pan dulce a partir de piezas modelo. |

## 2. Caso de uso

### CU-05 · Hornear un lote a partir de la pieza modelo — **Prototype**
- **Problema:** configurar una pieza (receta, gramaje, decoración) es costoso; el lote debe salir idéntico al modelo.
- **Flujo principal:** la `VitrinaPrototipos` clona la pieza modelo N veces; una pieza se personaliza sin afectar a las demás.
- **Criterio de aceptación:** la copia es profunda (ingredientes y decoración no se comparten).

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. Montos con `BigDecimal` (nunca `double`).
