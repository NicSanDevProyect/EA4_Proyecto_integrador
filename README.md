# Tienda Universitaria IU Digital — Calculadora de descuentos

Proyecto integrador (**EA4**) de **Programación Orientada a Objetos II** (PREICA2602B020046) de la Institución Universitaria Digital de Antioquia (IU Digital). Docente: Jorge Armando Julio Cruz.

Aplicación de escritorio en **Java puro** (JDK, Swing y JDBC; sin frameworks) que calcula el descuento de una compra en una tienda universitaria. La única librería externa es el driver JDBC de SQLite (`lib/sqlite-jdbc-3.36.0.3.jar`), que se incluye en el repositorio.

## Integrantes

| Integrante | GitHub |
|---|---|
| Nicolás Alberto Santa Ochoa | [NicSanDevProyect](https://github.com/NicSanDevProyect) |
| Clara Valentina Zapata Escobar | [valenzpta1-code](https://github.com/valenzpta1-code) |

## Qué integra el proyecto

| Unidad | Contenido | Dónde se aplica |
|---|---|---|
| I. Diseño y estructura | Diagrama de clases, herencia, polimorfismo, SOLID | `Producto` → `Bebida` y `Comida`; interfaz `ReglaDescuento`; separación en capas |
| II. Lógica y versiones | Interfaz funcional, expresión lambda, Git | `ReglaDescuento` (`@FunctionalInterface`) y `ReglasDescuento`; historial de este repositorio |
| III. Interfaz y persistencia | Swing, eventos, JDBC, excepciones | `VentanaDescuento`, `ConexionBD`, DAOs de productos y ventas |

## Regla de descuento

Si el total de la compra **supera $10.000 COP**, se aplica un descuento del **15 %**; si no, el descuento es **0 %**. La regla es una expresión lambda:

```java
ReglaDescuento regla = total -> total > 10_000 ? total * 15 / 100.0 : 0.0;
```

El umbral y el porcentaje viven en un solo lugar (`ReglasDescuento`).

### Agregar una regla nueva sin modificar el código existente

```java
ReglaDescuento mayorista = total -> total >= 50_000 ? total * 0.30 : 0.0;
CalculadoraDescuento calculadora = new CalculadoraDescuento(mayorista);
```

`CalculadoraDescuento` solo depende de la interfaz `ReglaDescuento`, que recibe por constructor (principio abierto/cerrado e inversión de dependencias). La regla activa se elige en `Main`.

## Requisitos

- JDK 17 o superior (probado con JDK 26).
- No se necesitan herramientas de construcción: los scripts usan solo `javac` y `java`.

## Ejecución

Desde la raíz del repositorio:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\run.ps1
```

En Linux o macOS: `./scripts/run.sh`.

Al iniciar, la aplicación intenta la conexión JDBC a una base SQLite local (`tienda_universitaria.db`, se crea sola) y muestra el resultado en el área de texto. Pruebas de error:

```powershell
# URL de base de datos inaccesible (SQLException)
powershell -ExecutionPolicy Bypass -File scripts\run.ps1 -Url "jdbc:sqlite:C:/carpeta/inexistente/tienda.db"

# Sin el driver en el classpath (ClassNotFoundException)
powershell -ExecutionPolicy Bypass -File scripts\run.ps1 -SinDriver
```

En ambos casos la ventana sigue funcionando con el catálogo en memoria, sin guardar las ventas.

## Pruebas

```powershell
powershell -ExecutionPolicy Bypass -File scripts\test.ps1
```

Son 36 pruebas propias, sin JUnit, sobre la lógica de descuento, el modelo y la persistencia (incluyen los casos de driver ausente y base inaccesible). Terminan con código de salida distinto de 0 si alguna falla.

## Manejo de errores JDBC

| Situación | Excepción | Qué se muestra |
|---|---|---|
| Falta el driver | `ClassNotFoundException` | Mensaje con la clase buscada y cómo corregirlo |
| Base inaccesible | `SQLException` | Mensaje con la URL y el detalle técnico |
| Error al guardar una venta | `SQLException` | Mensaje en el área de resultados |

Todas las operaciones abren su conexión con `try-with-resources`, por lo que se cierra siempre, con éxito o con error.

## Estructura

```
src/co/edu/iudigital/tienda/
├── Main.java                  Punto de entrada: arma las dependencias
├── modelo/                    Producto (abstracta), Bebida, Comida
├── logica/                    ReglaDescuento, ReglasDescuento, CalculadoraDescuento, ResultadoDescuento
├── persistencia/              ConexionBD, InicializadorBD, DAOs de productos y ventas
└── vista/                     VentanaDescuento (Swing), FormatoMoneda
test/                          Pruebas sin frameworks
lib/                           Driver JDBC de SQLite
scripts/                       run y test (PowerShell y bash)
docs/                          Diagramas UML, capturas de ejecución e informe
antecedentes/                  Trabajos de las unidades I, II y III
```

## Diseño

![Diagrama de clases del modelo y la lógica](docs/diagrama_clases.png)

![Diagrama de la capa de persistencia](docs/diagrama_persistencia.png)

| Principio | Dónde se ve |
|---|---|
| Responsabilidad única | Cada clase tiene una tarea: modelo, cálculo, conexión o ventana |
| Abierto/cerrado | Una regla nueva es otra lambda; no se modifica `CalculadoraDescuento` |
| Sustitución de Liskov | `Bebida` y `Comida` se usan donde se espera un `Producto` |
| Segregación de interfaces | `ReglaDescuento`, `ProductoDAO` y `VentaDAO` declaran solo lo necesario |
| Inversión de dependencias | La vista y la calculadora dependen de abstracciones inyectadas desde `Main` |

## Antecedentes

La carpeta [`antecedentes/`](antecedentes) reúne, en orden, lo desarrollado en las unidades I (EA1), II (EA2) y III (EA3), con los enlaces a sus repositorios originales.

## Informe

El informe del proyecto (Word y PDF, normas APA 7.ª edición) está en `docs/informe/`.
