package co.edu.iudigital.tienda.persistencia;

import co.edu.iudigital.tienda.modelo.Bebida;
import co.edu.iudigital.tienda.modelo.Comida;
import co.edu.iudigital.tienda.modelo.Producto;

import java.util.List;

/** Catálogo inicial de la tienda (precios en pesos colombianos). */
public final class CatalogoSemilla {

    private CatalogoSemilla() {
    }

    public static List<Producto> productos() {
        return List.of(
                new Bebida("Café tinto", 2_500, 250),
                new Bebida("Jugo natural", 4_500, 350),
                new Bebida("Agua", 2_000, 600),
                new Comida("Empanada", 3_000, 280),
                new Comida("Sándwich", 8_500, 450),
                new Comida("Almuerzo del día", 14_000, 750)
        );
    }
}
