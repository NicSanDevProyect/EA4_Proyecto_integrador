package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.modelo.Producto;

import java.sql.SQLException;
import java.util.List;

/** Contrato de acceso al catálogo de productos; la vista depende de esta abstracción. */
public interface ProductoDAO {

    List<Producto> listar() throws SQLException;
}
