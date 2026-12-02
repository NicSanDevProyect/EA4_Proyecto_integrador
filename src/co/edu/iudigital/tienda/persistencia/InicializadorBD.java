package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

/** Crea las tablas de la tienda y carga el catálogo inicial si la base está vacía. */
public class InicializadorBD {

    private static final String CREAR_PRODUCTO =
            "CREATE TABLE IF NOT EXISTS producto ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nombre TEXT NOT NULL, "
                    + "tipo TEXT NOT NULL CHECK (tipo IN ('BEBIDA', 'COMIDA')), "
                    + "precio REAL NOT NULL CHECK (precio >= 0), "
                    + "medida INTEGER NOT NULL)";

    private static final String CREAR_VENTA =
            "CREATE TABLE IF NOT EXISTS venta ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "fecha TEXT NOT NULL, "
                    + "subtotal REAL NOT NULL, "
                    + "porcentaje REAL NOT NULL, "
                    + "descuento REAL NOT NULL, "
                    + "total REAL NOT NULL)";

    private final ConexionBD conexion;

    public InicializadorBD(ConexionBD conexion) {
        this.conexion = conexion;
    }

    public void inicializar() throws SQLException {
        try (Connection c = conexion.abrir();
             Statement sentencia = c.createStatement()) {

            sentencia.executeUpdate(CREAR_PRODUCTO);
            sentencia.executeUpdate(CREAR_VENTA);

            if (tablaProductoVacia(sentencia)) {
                sembrarCatalogo(c);
            }
        }
    }

    private boolean tablaProductoVacia(Statement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM producto")) {
            return resultado.next() && resultado.getInt(1) == 0;
        }
    }

    private void sembrarCatalogo(Connection c) throws SQLException {
        String sql = "INSERT INTO producto (nombre, tipo, precio, medida) VALUES (?, ?, ?, ?)";
        boolean autoCommitOriginal = c.getAutoCommit();
        c.setAutoCommit(false);
        try (PreparedStatement insertar = c.prepareStatement(sql)) {
            for (Producto producto : CatalogoSemilla.productos()) {
                insertar.setString(1, producto.getNombre());
                insertar.setString(2, producto.categoria().toUpperCase(Locale.ROOT));
                insertar.setDouble(3, producto.getPrecioBase());
                insertar.setInt(4, producto.medida());
                insertar.addBatch();
            }
            insertar.executeBatch();
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(autoCommitOriginal);
        }
    }
}
