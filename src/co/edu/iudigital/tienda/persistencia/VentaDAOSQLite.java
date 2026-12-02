package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.logica.ResultadoDescuento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/** Registra cada cálculo de descuento en la tabla {@code venta} de SQLite. */
public class VentaDAOSQLite implements VentaDAO {

    private final ConexionBD conexion;

    public VentaDAOSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public long guardar(ResultadoDescuento resultado) throws SQLException {
        String sql = "INSERT INTO venta (fecha, subtotal, porcentaje, descuento, total) VALUES (?, ?, ?, ?, ?)";

        try (Connection c = conexion.abrir();
             PreparedStatement insertar = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            insertar.setString(1, LocalDateTime.now().withNano(0).toString());
            insertar.setDouble(2, resultado.subtotal());
            insertar.setDouble(3, resultado.porcentajeAplicado());
            insertar.setDouble(4, resultado.descuento());
            insertar.setDouble(5, resultado.total());
            insertar.executeUpdate();

            try (ResultSet claves = insertar.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getLong(1);
                }
            }
            throw new SQLException("No se obtuvo el identificador de la venta registrada.");
        }
    }

    @Override
    public int contar() throws SQLException {
        try (Connection c = conexion.abrir();
             Statement consulta = c.createStatement();
             ResultSet resultado = consulta.executeQuery("SELECT COUNT(*) FROM venta")) {
            return resultado.next() ? resultado.getInt(1) : 0;
        }
    }
}
