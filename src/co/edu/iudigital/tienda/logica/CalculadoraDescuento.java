package co.edu.iudigital.tienda.logica;

import java.util.Objects;

/**
 * Servicio de la capa de lógica que calcula el descuento de una compra.
 *
 * <p>No conoce la interfaz gráfica ni la base de datos, y depende solo de la
 * abstracción {@link ReglaDescuento}, que recibe por constructor (inversión de
 * dependencias). Cambiar la regla de descuento no requiere modificar esta clase.</p>
 */
public class CalculadoraDescuento {

    private final ReglaDescuento regla;

    public CalculadoraDescuento(ReglaDescuento regla) {
        this.regla = Objects.requireNonNull(regla, "La regla de descuento es obligatoria.");
    }

    /**
     * @param subtotal valor de la compra antes de descuento
     * @throws IllegalArgumentException si el subtotal es negativo o no es un número finito
     * @throws IllegalStateException    si la regla devuelve un descuento fuera del rango válido
     */
    public ResultadoDescuento calcular(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("El monto debe ser un número no negativo.");
        }
        double descuento = regla.calcularDescuento(subtotal);
        if (descuento < 0 || descuento > subtotal) {
            throw new IllegalStateException("La regla de descuento devolvió un valor inválido: " + descuento);
        }
        return new ResultadoDescuento(subtotal, descuento, subtotal - descuento);
    }
}
