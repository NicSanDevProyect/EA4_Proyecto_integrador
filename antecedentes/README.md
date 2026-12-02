# Antecedentes del proyecto integrador

El EA4 reúne en una sola aplicación lo desarrollado en las tres actividades anteriores de la asignatura. Esta carpeta conserva, en orden, lo entregado en cada una para que se pueda ver de dónde viene cada parte del proyecto.

| Unidad | Actividad | Carpeta | Qué aportó al EA4 |
|---|---|---|---|
| I. Diseño y estructura | EA1. Diagrama de clases | [`U1_EA1_Diagrama_de_clases`](U1_EA1_Diagrama_de_clases) | Diagrama UML de un sistema de biblioteca con herencia (`Libro` → `LibroFisico` y `LibroDigital`), polimorfismo y una interfaz de estrategia (`PoliticaMora`). Es el modelo de diseño que se replica con `Producto` → `Bebida` y `Comida` y la interfaz `ReglaDescuento`. |
| II. Lógica y versiones | EA2. Creación de repositorio | [`U2_EA2_Creacion_de_repositorio`](U2_EA2_Creacion_de_repositorio) | Programación funcional en Java: lambdas, funciones de orden superior y condiciones recibidas como parámetro (`Predicate`, `Function`). Además, el flujo de trabajo en Git entre los dos integrantes, que se repite en este repositorio. |
| III. Interfaz y persistencia | EA3. Incorporando UI y BD | [`U3_EA3_Incorporando_UI_y_BD`](U3_EA3_Incorporando_UI_y_BD) | Ventana Swing con conexión JDBC a SQLite, `try-with-resources` y captura de `ClassNotFoundException` y `SQLException`. Es la base de `VentanaDescuento` y de la capa `persistencia`. |

## Repositorios originales

| Actividad | Repositorio de Nicolás Alberto Santa Ochoa | Repositorio de Clara Valentina Zapata Escobar |
|---|---|---|
| EA1 | Sin repositorio (entrega en PDF) | Sin repositorio (entrega en PDF) |
| EA2 | https://github.com/NicSanDevProyect/tecnomovil-data | https://github.com/valenzpta1-code/tecnomovil-data |
| EA3 | https://github.com/NicSanDevProyect/EA3_Incorporando_UI_y_BD | https://github.com/valenzpta1-code/EA3_Incorporando_UI_y_BD |

Estos archivos se conservan como referencia y **no forman parte de la compilación** del proyecto: los scripts de `scripts/` solo compilan `src/` y `test/`.
