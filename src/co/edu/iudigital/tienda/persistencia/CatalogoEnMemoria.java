package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.modelo.Producto;

import java.util.List;

/** Catálogo de respaldo que se usa cuando la base de datos no está disponible. */
public class CatalogoEnMemoria implements ProductoDAO {

    @Override
    public List<Producto> listar() {
        return CatalogoSemilla.productos();
    }
}
