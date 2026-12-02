package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.modelo.Bebida;
import co.edu.iudigital.tienda.modelo.Comida;
import co.edu.iudigital.tienda.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Lee el catálogo desde SQLite y construye el objeto que corresponde a cada tipo (polimorfismo). */
public class ProductoDAOSQLite implements ProductoDAO {

    private final ConexionBD conexion;

    public ProductoDAOSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public List<Producto> listar() throws SQLException {
        String sql = "SELECT nombre, tipo, precio, medida FROM producto ORDER BY id";
        List<Producto> productos = new ArrayList<>();

        try (Connection c = conexion.abrir();
             PreparedStatement consulta = c.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {
                productos.add(crearProducto(
                        resultado.getString("nombre"),
                        resultado.getString("tipo"),
                        resultado.getDouble("precio"),
                        resultado.getInt("medida")));
            }
        }
        return productos;
    }

    private Producto crearProducto(String nombre, String tipo, double precio, int medida) throws SQLException {
        switch (tipo) {
            case "BEBIDA":
                return new Bebida(nombre, precio, medida);
            case "COMIDA":
                return new Comida(nombre, precio, medida);
            default:
                throw new SQLException("Tipo de producto desconocido en la base de datos: " + tipo);
        }
    }
}
