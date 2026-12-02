package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.logica.ResultadoDescuento;

/** Implementación para cuando no hay base de datos: acepta el cálculo pero no lo guarda. */
public class VentaDAOSinBD implements VentaDAO {

    @Override
    public long guardar(ResultadoDescuento resultado) {
        return -1;
    }

    @Override
    public int contar() {
        return 0;
    }
}
