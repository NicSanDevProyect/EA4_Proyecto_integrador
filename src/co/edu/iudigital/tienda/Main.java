package co.edu.iudigital.tienda;

import co.edu.iudigital.tienda.logica.CalculadoraDescuento;
import co.edu.iudigital.tienda.logica.ReglasDescuento;
import co.edu.iudigital.tienda.modelo.Bebida;
import co.edu.iudigital.tienda.modelo.Comida;
import co.edu.iudigital.tienda.modelo.Producto;
import co.edu.iudigital.tienda.persistencia.ConexionBD;
import co.edu.iudigital.tienda.persistencia.EstadoConexion;
import co.edu.iudigital.tienda.vista.VentanaDescuento;

import javax.swing.SwingUtilities;
import java.util.List;

/** Punto de entrada: arma las dependencias, intenta la conexión inicial y abre la ventana. */
public final class Main {

    private Main() {
    }

    /**
     * @param args opcional: URL JDBC de la base de datos (por defecto, el archivo local de la tienda)
     */
    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : ConexionBD.URL_POR_DEFECTO;
        EstadoConexion estado = new ConexionBD(url).probar();

        CalculadoraDescuento calculadora = new CalculadoraDescuento(ReglasDescuento.estandar());
        List<Producto> catalogo = catalogoBasico();

        SwingUtilities.invokeLater(() -> new VentanaDescuento(calculadora, catalogo, estado).setVisible(true));
    }

    private static List<Producto> catalogoBasico() {
        return List.of(
                new Bebida("Café tinto", 2_500, 250),
                new Comida("Empanada", 3_000, 280),
                new Comida("Sándwich", 8_500, 450)
        );
    }
}
