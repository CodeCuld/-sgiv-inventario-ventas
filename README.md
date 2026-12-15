# SGIV — Sistema de Gestión de Inventario y Ventas

Aplicación de escritorio Java 21 + Swing + Maven para administrar productos, registrar ventas, controlar existencias y despachar pedidos.

## Requisitos
- JDK 21
- IntelliJ IDEA
- Maven 3.9+ (IntelliJ puede usar su Maven integrado)

## Abrir y ejecutar
1. Descomprime el proyecto.
2. IntelliJ IDEA → **File → Open** → selecciona el archivo `pom.xml`.
3. Importa como proyecto Maven y configura Project SDK = Java 21.
4. Espera la descarga de dependencias.
5. Ejecuta `com.sgiv.Main`.

Desde terminal: `mvn clean test` y luego `mvn compile exec:java`.

## Funcionalidades
- Alta, edición, búsqueda y eliminación de productos (se impide borrar productos con ventas asociadas).
- Registro de ventas con validación de stock y cálculo de totales.
- Descuento automático de existencias al vender.
- Cola FIFO de pedidos pendientes de despacho.
- Pila LIFO para deshacer la última venta o recepción de stock.
- Historial de movimientos, estadísticas y alertas de stock mínimo.
- Persistencia JSON en `data/`.

## Colecciones y programación funcional
`LinkedHashMap` para catálogo por SKU; `ArrayList` para ventas y movimientos; `ArrayDeque` para cola y pila; `HashSet` para categorías. Streams, lambdas, `Predicate` y `Comparator` se usan para búsquedas, filtros, ordenamiento y métricas. Los modelos son records inmutables.

## Persistencia y limitaciones
Los archivos `productos.json`, `ventas.json`, `pedidos.json` y `movimientos.json` se guardan en `data/`. Aplicación local para un usuario/instancia; no sincroniza equipos ni reemplaza una base de datos multiusuario. La pila de deshacer es temporal y se reinicia al cerrar. Realiza copias de seguridad de `data/`.

## Formularios IntelliJ GUI Designer
`src/main/resources/forms/` contiene `.form` enlazados mediante `bind-to-class` a clases de vista reales. Son fuentes editables del diseñador. Para mantener la ejecución Maven portable, los componentes Swing se construyen explícitamente en Java; no se depende de instrumentación de formularios exclusiva del IDE. Si editas el diseño, sincroniza los campos enlazados con la clase correspondiente.

## Pruebas
`mvn test` ejecuta pruebas JUnit 5 para inventario, ventas, cola FIFO y pila/deshacer.
