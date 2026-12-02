# EA3. Incorporando UI y BD — ConexionTester

Aplicación de escritorio en Java (Swing + JDBC, sin frameworks externos) que permite ingresar la URL, el usuario y la contraseña de una base de datos y validar la conexión, mostrando en verde el éxito y en rojo los errores de JDBC (`ClassNotFoundException` y `SQLException`).

**Asignatura:** Programación Orientada a Objetos II — Institución Universitaria Digital de Antioquia (IU Digital)

**Integrantes:** Nicolás Alberto Santa Ochoa y Clara Valentina Zapata Escobar

## Requisitos

- JDK 17 o superior (desarrollado con JDK 26).
- Driver [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) (`sqlite-jdbc-3.36.0.3.jar`). No se incluye en el repositorio: se descarga y se agrega como librería del proyecto (IntelliJ: *Project Structure > Libraries*).

## Ejecución por consola

```bash
javac -d out src/ConexionTester.java
java -cp "out;sqlite-jdbc-3.36.0.3.jar" ConexionTester   # en Linux/macOS use ":" en lugar de ";"
```

## Estructura

```
src/ConexionTester.java   Interfaz Swing y lógica de conexión JDBC
docs/                      Informe de la actividad (Word y PDF)
```

## Pruebas realizadas

| # | Caso | URL de prueba | Resultado esperado |
|---|------|---------------|--------------------|
| 1 | Interfaz inicial | — | Ventana con campos, botón y área de resultados |
| 2 | Conexión exitosa | `jdbc:sqlite:inventario.db` | Mensaje verde "Conexión exitosa" |
| 3 | Ruta inexistente | `jdbc:sqlite:/carpeta/inexistente/x.db` | Mensaje rojo "Fallo de conexión" + detalle |
| 4 | URL no JDBC | `prueba` | Mensaje rojo "El tipo de base de datos no es compatible." |
| 5 | Driver ausente | `jdbc:sqlite:inventario.db` sin el `.jar` | Mensaje rojo "Fallo del driver" |
| 6 | URL vacía | (vacío) | Mensaje rojo "Debe ingresar la URL de conexión." |
