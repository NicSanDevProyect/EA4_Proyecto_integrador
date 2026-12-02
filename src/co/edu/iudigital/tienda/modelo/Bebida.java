package co.edu.iudigital.tienda.modelo;

/** Producto líquido que se vende por volumen (mililitros). */
public class Bebida extends Producto {

    private final int volumenMl;

    public Bebida(String nombre, double precioBase, int volumenMl) {
        super(nombre, precioBase);
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen de la bebida debe ser mayor que cero.");
        }
        this.volumenMl = volumenMl;
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    @Override
    public String categoria() {
        return "Bebida";
    }

    @Override
    public int medida() {
        return volumenMl;
    }

    @Override
    public String descripcion() {
        return getNombre() + " (" + volumenMl + " ml)";
    }
}
