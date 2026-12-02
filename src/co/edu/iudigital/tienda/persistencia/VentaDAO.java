package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.logica.ResultadoDescuento;

import java.sql.SQLException;

/** Contrato de persistencia de las ventas calculadas. */
public interface VentaDAO {

    /**
     * Guarda el resultado de un cálculo.
     *
     * @return identificador de la venta registrada, o -1 si no hay base de datos y no se guardó
     */
    long guardar(ResultadoDescuento resultado) throws SQLException;

    /** Cantidad de ventas registradas. */
    int contar() throws SQLException;
}
