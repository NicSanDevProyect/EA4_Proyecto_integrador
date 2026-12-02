package co.edu.iudigital.tienda.logica;

import java.util.Arrays;

/**
 * Fábrica de reglas de descuento escritas como expresiones lambda.
 *
 * <p>Concentra en un solo lugar los parámetros de la regla vigente de la tienda:
 * si el total supera {@link #UMBRAL_COP} se aplica el {@link #PORCENTAJE_ESTANDAR} %;
 * en caso contrario el descuento es 0 %.</p>
 */
public final class ReglasDescuento {

    /** Total (en pesos colombianos) a partir del cual se aplica el descuento. */
    public static final double UMBRAL_COP = 10_000;

    /** Porcentaje de descuento de la regla estándar. */
    public static final double PORCENTAJE_ESTANDAR = 15;

    private ReglasDescuento() {
    }

    /** Regla vigente: más de {@link #UMBRAL_COP} implica {@link #PORCENTAJE_ESTANDAR} % de descuento. */
    public static ReglaDescuento estandar() {
        return porMonto(UMBRAL_COP, PORCENTAJE_ESTANDAR);
    }

    /**
     * Descuento porcentual para compras cuyo total supera un umbral.
     *
     * @param umbral     total desde el cual (estrictamente mayor) se aplica el descuento
     * @param porcentaje porcentaje entre 0 y 100
     */
    public static ReglaDescuento porMonto(double umbral, double porcentaje) {
        if (umbral < 0) {
            throw new IllegalArgumentException("El umbral no puede ser negativo.");
        }
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100.");
        }
        return total -> total > umbral ? total * porcentaje / 100.0 : 0.0;
    }

    /** Regla que nunca descuenta. */
    public static ReglaDescuento sinDescuento() {
        return total -> 0.0;
    }

    /** Combina varias reglas y aplica la que otorgue el mayor descuento al cliente. */
    public static ReglaDescuento mejorDe(ReglaDescuento... reglas) {
        ReglaDescuento[] copia = reglas.clone();
        return total -> Arrays.stream(copia)
                .mapToDouble(regla -> regla.calcularDescuento(total))
                .max()
                .orElse(0.0);
    }
}
