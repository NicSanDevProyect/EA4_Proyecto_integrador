package co.edu.iudigital.tienda.logica;

/**
 * Resultado inmutable del cálculo de una compra.
 *
 * @param subtotal  total antes de descuento
 * @param descuento valor descontado
 * @param total     valor final a pagar
 */
public record ResultadoDescuento(double subtotal, double descuento, double total) {

    /** Porcentaje efectivo de descuento respecto del subtotal (0 si el subtotal es 0). */
    public double porcentajeAplicado() {
        return subtotal == 0 ? 0.0 : descuento / subtotal * 100.0;
    }
}
