package co.edu.iudigital.tienda.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acceso a la base de datos local SQLite mediante JDBC.
 *
 * <p>Cada operación abre su propia conexión y la cierra con
 * <em>try-with-resources</em>, de modo que nunca queda una conexión abierta,
 * ya sea que la operación termine bien o con error.</p>
 */
public class ConexionBD {

    public static final String DRIVER_SQLITE = "org.sqlite.JDBC";
    public static final String URL_POR_DEFECTO = "jdbc:sqlite:tienda_universitaria.db";

    private final String url;
    private final String claseDriver;

    public ConexionBD(String url) {
        this(url, DRIVER_SQLITE);
    }

    public ConexionBD(String url, String claseDriver) {
        this.url = url;
        this.claseDriver = claseDriver;
    }

    public String getUrl() {
        return url;
    }

    /** Abre una conexión nueva; quien la recibe es responsable de cerrarla (try-with-resources). */
    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Intenta la conexión inicial: carga el driver, abre la base y ejecuta una
     * consulta simple. Nunca lanza excepciones: devuelve un {@link EstadoConexion}
     * con un mensaje claro para cada tipo de fallo.
     */
    public EstadoConexion probar() {
        try {
            Class.forName(claseDriver);

            try (Connection conexion = abrir();
                 Statement consulta = conexion.createStatement();
                 ResultSet resultado = consulta.executeQuery("SELECT sqlite_version()")) {

                String version = resultado.next() ? resultado.getString(1) : "desconocida";
                return new EstadoConexion(true,
                        "Conexión establecida con SQLite " + version + ".\nBase de datos: " + url);
            }

        } catch (ClassNotFoundException e) {
            return new EstadoConexion(false,
                    "ERROR DE DRIVER (ClassNotFoundException): no se encontró la clase «" + claseDriver + "».\n"
                            + "Verifique que el archivo sqlite-jdbc-*.jar esté en la carpeta lib/ y en el classpath.\n"
                            + "La aplicación continúa con el catálogo en memoria y sin guardar ventas.");

        } catch (SQLException e) {
            return new EstadoConexion(false,
                    "ERROR DE CONEXIÓN (SQLException): no se pudo abrir la base de datos «" + url + "».\n"
                            + "Detalle: " + e.getMessage() + "\n"
                            + "La aplicación continúa con el catálogo en memoria y sin guardar ventas.");

        } catch (LinkageError e) {
            // El driver existe pero no se pudo inicializar (dependencia faltante o librería nativa).
            return new EstadoConexion(false,
                    "ERROR DE DRIVER (" + e.getClass().getSimpleName() + "): el driver «" + claseDriver
                            + "» no se pudo inicializar.\n"
                            + "Detalle: " + e.getMessage() + "\n"
                            + "La aplicación continúa con el catálogo en memoria y sin guardar ventas.");
        }
    }
}
