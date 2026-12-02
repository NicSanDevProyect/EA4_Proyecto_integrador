package co.edu.iudigital.tienda;

import co.edu.iudigital.tienda.logica.CalculadoraDescuento;
import co.edu.iudigital.tienda.logica.ReglasDescuento;
import co.edu.iudigital.tienda.modelo.Producto;
import co.edu.iudigital.tienda.persistencia.CatalogoEnMemoria;
import co.edu.iudigital.tienda.persistencia.ConexionBD;
import co.edu.iudigital.tienda.persistencia.EstadoConexion;
import co.edu.iudigital.tienda.persistencia.InicializadorBD;
import co.edu.iudigital.tienda.persistencia.ProductoDAOSQLite;
import co.edu.iudigital.tienda.persistencia.VentaDAO;
import co.edu.iudigital.tienda.persistencia.VentaDAOSQLite;
import co.edu.iudigital.tienda.persistencia.VentaDAOSinBD;
import co.edu.iudigital.tienda.vista.VentanaDescuento;

import javax.swing.SwingUtilities;
import java.sql.SQLException;
import java.util.List;

/** Punto de entrada: arma las dependencias, intenta la conexión inicial y abre la ventana. */
public final class Main {

    /** Datos con los que arranca la ventana, según haya o no base de datos disponible. */
    private record DatosIniciales(List<Producto> catalogo, VentaDAO ventas, EstadoConexion estado) {
    }

    private Main() {
    }

    /**
     * @param args opcional: URL JDBC de la base de datos (por defecto, el archivo local de la tienda)
     */
    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : ConexionBD.URL_POR_DEFECTO;
        DatosIniciales datos = prepararDatos(new ConexionBD(url));

        // La regla de descuento se inyecta aquí: para cambiarla basta con otra lambda.
        CalculadoraDescuento calculadora = new CalculadoraDescuento(ReglasDescuento.estandar());

        SwingUtilities.invokeLater(() ->
                new VentanaDescuento(calculadora, datos.catalogo(), datos.ventas(), datos.estado())
                        .setVisible(true));
    }

    /**
     * Intenta la conexión JDBC inicial. Si funciona, prepara las tablas y lee el catálogo
     * desde SQLite; si no, la aplicación sigue con el catálogo en memoria y sin guardar ventas.
     */
    private static DatosIniciales prepararDatos(ConexionBD conexion) {
        EstadoConexion estado = conexion.probar();

        if (estado.ok()) {
            try {
                new InicializadorBD(conexion).inicializar();
                List<Producto> catalogo = new ProductoDAOSQLite(conexion).listar();
                return new DatosIniciales(catalogo, new VentaDAOSQLite(conexion), estado);
            } catch (SQLException e) {
                estado = new EstadoConexion(false, estado.mensaje()
                        + "\nERROR (SQLException) al preparar la base de datos: " + e.getMessage()
                        + "\nLa aplicación continúa con el catálogo en memoria y sin guardar ventas.");
            }
        }
        return new DatosIniciales(new CatalogoEnMemoria().listar(), new VentaDAOSinBD(), estado);
    }
}
