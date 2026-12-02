package co.edu.iudigital.tienda;

import co.edu.iudigital.tienda.logica.CalculadoraDescuento;
import co.edu.iudigital.tienda.logica.ReglaDescuento;
import co.edu.iudigital.tienda.logica.ReglasDescuento;
import co.edu.iudigital.tienda.logica.ResultadoDescuento;
import co.edu.iudigital.tienda.modelo.Bebida;
import co.edu.iudigital.tienda.modelo.Comida;
import co.edu.iudigital.tienda.modelo.Producto;
import co.edu.iudigital.tienda.persistencia.CatalogoEnMemoria;
import co.edu.iudigital.tienda.persistencia.CatalogoSemilla;
import co.edu.iudigital.tienda.persistencia.ConexionBD;
import co.edu.iudigital.tienda.persistencia.EstadoConexion;
import co.edu.iudigital.tienda.persistencia.InicializadorBD;
import co.edu.iudigital.tienda.persistencia.ProductoDAOSQLite;
import co.edu.iudigital.tienda.persistencia.VentaDAOSQLite;
import co.edu.iudigital.tienda.persistencia.VentaDAOSinBD;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Pruebas propias sin frameworks (no usa JUnit): se ejecutan con {@code scripts/test.ps1}
 * o {@code scripts/test.sh} y terminan con código de salida distinto de 0 si alguna falla.
 */
public final class PruebasDescuento {

    private static int ejecutadas = 0;
    private static int fallidas = 0;

    private PruebasDescuento() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== Lógica de descuento (lambda y principio abierto/cerrado) ==");
        pruebasLogica();
        System.out.println("== Modelo (herencia y polimorfismo) ==");
        pruebasModelo();
        System.out.println("== Persistencia JDBC y manejo de excepciones ==");
        pruebasPersistencia();

        System.out.printf("%n%d pruebas ejecutadas, %d fallidas.%n", ejecutadas, fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------
    // LÓGICA
    // ---------------------------------------------------------------
    private static void pruebasLogica() {
        CalculadoraDescuento calculadora = new CalculadoraDescuento(ReglasDescuento.estandar());

        ResultadoDescuento sobreUmbral = calculadora.calcular(12_000);
        verificar("12.000 supera el umbral: descuento de 1.800", casi(sobreUmbral.descuento(), 1_800));
        verificar("12.000 supera el umbral: total de 10.200", casi(sobreUmbral.total(), 10_200));
        verificar("12.000 supera el umbral: porcentaje aplicado 15 %", casi(sobreUmbral.porcentajeAplicado(), 15));

        verificar("Exactamente en el umbral (10.000) no hay descuento",
                casi(calculadora.calcular(ReglasDescuento.UMBRAL_COP).descuento(), 0));
        verificar("Justo por encima del umbral (10.000,01) sí hay descuento",
                calculadora.calcular(ReglasDescuento.UMBRAL_COP + 0.01).descuento() > 0);
        verificar("Por debajo del umbral (9.999) no hay descuento",
                casi(calculadora.calcular(9_999).descuento(), 0));

        ResultadoDescuento cero = calculadora.calcular(0);
        verificar("Monto 0: sin descuento, total 0 y porcentaje 0", casi(cero.total(), 0)
                && casi(cero.descuento(), 0) && casi(cero.porcentajeAplicado(), 0));

        verificar("Monto negativo lanza IllegalArgumentException",
                lanza(IllegalArgumentException.class, () -> calculadora.calcular(-1)));
        verificar("Monto NaN lanza IllegalArgumentException",
                lanza(IllegalArgumentException.class, () -> calculadora.calcular(Double.NaN)));
        verificar("Regla nula lanza NullPointerException",
                lanza(NullPointerException.class, () -> new CalculadoraDescuento(null)));
        verificar("Regla que descuenta más que el total lanza IllegalStateException",
                lanza(IllegalStateException.class, () -> new CalculadoraDescuento(total -> total * 2).calcular(100)));

        // Principio abierto/cerrado: una regla nueva es solo otra lambda; no se modifica ninguna clase.
        ReglaDescuento mayorista = total -> total >= 50_000 ? total * 0.30 : 0.0;
        verificar("Regla nueva (lambda) sin tocar el código existente: 30 % desde 50.000",
                casi(new CalculadoraDescuento(mayorista).calcular(60_000).descuento(), 18_000));

        ReglaDescuento mejor = ReglasDescuento.mejorDe(ReglasDescuento.estandar(), mayorista);
        verificar("mejorDe elige el mayor descuento (60.000 -> 18.000)",
                casi(new CalculadoraDescuento(mejor).calcular(60_000).descuento(), 18_000));
        verificar("mejorDe elige el mayor descuento (12.000 -> 1.800)",
                casi(new CalculadoraDescuento(mejor).calcular(12_000).descuento(), 1_800));
        verificar("sinDescuento nunca descuenta",
                casi(new CalculadoraDescuento(ReglasDescuento.sinDescuento()).calcular(1_000_000).descuento(), 0));
        verificar("porMonto con porcentaje fuera de rango lanza IllegalArgumentException",
                lanza(IllegalArgumentException.class, () -> ReglasDescuento.porMonto(100, 150)));
    }

    // ---------------------------------------------------------------
    // MODELO
    // ---------------------------------------------------------------
    private static void pruebasModelo() {
        List<Producto> productos = List.of(
                new Bebida("Agua", 2_000, 600),
                new Comida("Empanada", 3_000, 280));

        verificar("Cada subclase responde su propia categoría",
                productos.get(0).categoria().equals("Bebida") && productos.get(1).categoria().equals("Comida"));
        verificar("Descripción polimórfica de bebida", productos.get(0).descripcion().equals("Agua (600 ml)"));
        verificar("Descripción polimórfica de comida", productos.get(1).descripcion().equals("Empanada (280 kcal)"));
        verificar("Medida propia de cada tipo (ml y kcal)",
                productos.get(0).medida() == 600 && productos.get(1).medida() == 280);
        verificar("Se puede sumar el precio de una lista heterogénea de productos",
                casi(productos.stream().mapToDouble(Producto::getPrecioBase).sum(), 5_000));

        verificar("Producto sin nombre lanza IllegalArgumentException",
                lanza(IllegalArgumentException.class, () -> new Bebida(" ", 1_000, 200)));
        verificar("Producto con precio negativo lanza IllegalArgumentException",
                lanza(IllegalArgumentException.class, () -> new Comida("Pan", -1, 100)));
        verificar("Bebida con volumen 0 lanza IllegalArgumentException",
                lanza(IllegalArgumentException.class, () -> new Bebida("Agua", 1_000, 0)));

        List<Producto> semilla = CatalogoSemilla.productos();
        verificar("El catálogo inicial tiene 6 productos", semilla.size() == 6);
        verificar("El catálogo inicial tiene 3 bebidas y 3 comidas",
                semilla.stream().filter(p -> p instanceof Bebida).count() == 3
                        && semilla.stream().filter(p -> p instanceof Comida).count() == 3);
        verificar("El catálogo en memoria coincide con el inicial", new CatalogoEnMemoria().listar().size() == 6);
    }

    // ---------------------------------------------------------------
    // PERSISTENCIA
    // ---------------------------------------------------------------
    private static void pruebasPersistencia() throws Exception {
        Path temporal = Files.createTempFile("tienda-prueba", ".db");
        try {
            ConexionBD bd = new ConexionBD("jdbc:sqlite:" + temporal.toAbsolutePath());

            EstadoConexion estado = bd.probar();
            verificar("Conexión inicial exitosa a SQLite", estado.ok() && estado.mensaje().contains("SQLite"));

            new InicializadorBD(bd).inicializar();
            List<Producto> productos = new ProductoDAOSQLite(bd).listar();
            verificar("El catálogo se carga desde la base (6 productos)", productos.size() == 6);
            verificar("Los registros se convierten en Bebida o Comida según su tipo",
                    productos.get(0) instanceof Bebida && productos.get(5) instanceof Comida);

            new InicializadorBD(bd).inicializar();
            verificar("Inicializar de nuevo no duplica el catálogo",
                    new ProductoDAOSQLite(bd).listar().size() == 6);

            CalculadoraDescuento calculadora = new CalculadoraDescuento(ReglasDescuento.estandar());
            VentaDAOSQLite ventas = new VentaDAOSQLite(bd);
            long primera = ventas.guardar(calculadora.calcular(12_000));
            long segunda = ventas.guardar(calculadora.calcular(5_000));
            verificar("Cada venta recibe un identificador creciente", primera > 0 && segunda > primera);
            verificar("Las ventas quedan contadas en la base", ventas.contar() == 2);
        } finally {
            Files.deleteIfExists(temporal);
        }

        Path inexistente = Path.of(System.getProperty("java.io.tmpdir"), "carpeta-que-no-existe-xyz", "x.db");
        EstadoConexion sinRuta = new ConexionBD("jdbc:sqlite:" + inexistente.toAbsolutePath()).probar();
        verificar("Ruta inexistente: se captura SQLException con mensaje claro",
                !sinRuta.ok() && sinRuta.mensaje().contains("SQLException"));

        EstadoConexion sinDriver = new ConexionBD("jdbc:sqlite:x.db", "org.noexiste.Driver").probar();
        verificar("Driver ausente: se captura ClassNotFoundException con mensaje claro",
                !sinDriver.ok() && sinDriver.mensaje().contains("ClassNotFoundException"));

        VentaDAOSinBD sinBase = new VentaDAOSinBD();
        verificar("Sin base de datos la venta no se guarda (-1)",
                sinBase.guardar(new ResultadoDescuento(1, 0, 1)) == -1 && sinBase.contar() == 0);
    }

    // ---------------------------------------------------------------
    // UTILIDADES DE PRUEBA
    // ---------------------------------------------------------------
    private static void verificar(String nombre, boolean condicion) {
        ejecutadas++;
        if (condicion) {
            System.out.println("  [OK]    " + nombre);
        } else {
            fallidas++;
            System.out.println("  [FALLA] " + nombre);
        }
    }

    private static boolean casi(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    private static boolean lanza(Class<? extends Throwable> tipo, Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (Throwable e) {
            return tipo.isInstance(e);
        }
    }
}
