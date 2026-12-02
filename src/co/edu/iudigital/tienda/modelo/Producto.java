package co.edu.iudigital.tienda.modelo;

/**
 * Clase base de los productos que vende la tienda universitaria.
 *
 * <p>Define lo común (nombre y precio base) y deja a las subclases la parte que
 * cambia: la categoría, la medida propia de cada tipo de producto y su
 * descripción. De este modo el resto del sistema trabaja con {@code Producto}
 * sin conocer si se trata de una bebida o de una comida (polimorfismo).</p>
 */
public abstract class Producto {

    private final String nombre;
    private final double precioBase;

    protected Producto(String nombre, double precioBase) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (!Double.isFinite(precioBase) || precioBase < 0) {
            throw new IllegalArgumentException("El precio del producto no puede ser negativo.");
        }
        this.nombre = nombre.trim();
        this.precioBase = precioBase;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    /** Nombre de la categoría del producto (por ejemplo, "Bebida" o "Comida"). */
    public abstract String categoria();

    /** Dato numérico propio de cada tipo: mililitros en una bebida, kilocalorías en una comida. */
    public abstract int medida();

    /** Texto corto que identifica al producto e incluye su dato propio. */
    public abstract String descripcion();

    @Override
    public String toString() {
        return descripcion();
    }
}
