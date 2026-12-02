package co.edu.iudigital.tienda.modelo;

/** Producto alimenticio que se describe por su aporte energético (kilocalorías). */
public class Comida extends Producto {

    private final int calorias;

    public Comida(String nombre, double precioBase, int calorias) {
        super(nombre, precioBase);
        if (calorias < 0) {
            throw new IllegalArgumentException("Las calorías de la comida no pueden ser negativas.");
        }
        this.calorias = calorias;
    }

    public int getCalorias() {
        return calorias;
    }

    @Override
    public String categoria() {
        return "Comida";
    }

    @Override
    public int medida() {
        return calorias;
    }

    @Override
    public String descripcion() {
        return getNombre() + " (" + calorias + " kcal)";
    }
}
