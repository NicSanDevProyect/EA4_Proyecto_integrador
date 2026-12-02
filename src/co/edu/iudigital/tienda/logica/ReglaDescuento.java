package co.edu.iudigital.tienda.logica;

/**
 * Regla que, dado el total de una compra, determina el valor del descuento.
 *
 * <p>Es una interfaz funcional: cada regla nueva se escribe como una expresión
 * lambda y se entrega a {@link CalculadoraDescuento} sin modificar ninguna clase
 * existente (principio abierto/cerrado).</p>
 */
@FunctionalInterface
public interface ReglaDescuento {

    /**
     * @param total valor de la compra antes de descuento
     * @return valor (en pesos) que se descuenta; nunca mayor que el total
     */
    double calcularDescuento(double total);
}
