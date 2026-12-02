package co.edu.iudigital.tienda.vista;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formatos de presentación (pesos colombianos y porcentajes) para la interfaz. */
final class FormatoMoneda {

    private static final DecimalFormatSymbols SIMBOLOS =
            DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO"));

    private FormatoMoneda() {
    }

    /** Ejemplo: 12500.5 se muestra como {@code $12.500,5}. */
    static String pesos(double valor) {
        return new DecimalFormat("$#,##0.##", SIMBOLOS).format(valor);
    }

    /** Ejemplo: 15.0 se muestra como {@code 15 %}. */
    static String porcentaje(double valor) {
        return new DecimalFormat("#,##0.##", SIMBOLOS).format(valor) + " %";
    }
}
