package co.edu.iudigital.tienda.persistencia;

/**
 * Resultado del intento de conexión a la base de datos.
 *
 * @param ok      {@code true} si la conexión se estableció
 * @param mensaje texto informativo para mostrar al usuario (éxito o causa del error)
 */
public record EstadoConexion(boolean ok, String mensaje) {
}
