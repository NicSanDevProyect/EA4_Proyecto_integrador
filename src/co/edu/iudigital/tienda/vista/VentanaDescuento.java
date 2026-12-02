package co.edu.iudigital.tienda.vista;

import co.edu.iudigital.tienda.logica.CalculadoraDescuento;
import co.edu.iudigital.tienda.logica.ResultadoDescuento;
import co.edu.iudigital.tienda.modelo.Producto;
import co.edu.iudigital.tienda.persistencia.EstadoConexion;
import co.edu.iudigital.tienda.persistencia.VentaDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Ventana principal de la tienda (capa de vista).
 *
 * <p>Solo construye y muestra componentes Swing; el cálculo del descuento lo
 * realiza {@link CalculadoraDescuento} y el registro de ventas se delega en un
 * {@link VentaDAO}, de modo que la lógica de negocio y la persistencia quedan
 * separadas de la interfaz.</p>
 */
public class VentanaDescuento extends JFrame {

    private static final Color COLOR_EXITO = new Color(0, 128, 0);
    private static final Color COLOR_ERROR = new Color(192, 0, 0);

    private final CalculadoraDescuento calculadora;
    private final List<Producto> catalogo;
    private final VentaDAO ventas;
    private final EstadoConexion estado;

    private JList<Producto> listaProductos;
    private JButton botonAgregar;
    private JTextField campoMonto;
    private JButton botonCalcular;
    private JButton botonLimpiar;
    private JTextArea areaResultado;
    private JLabel etiquetaEstado;

    public VentanaDescuento(CalculadoraDescuento calculadora, List<Producto> catalogo,
                            VentaDAO ventas, EstadoConexion estado) {
        super("Tienda Universitaria IU Digital");
        this.calculadora = calculadora;
        this.catalogo = catalogo;
        this.ventas = ventas;
        this.estado = estado;
        construirInterfaz();
        configurarEventos();
    }

    // ---------------------------------------------------------------
    // CONSTRUCCIÓN DE LA INTERFAZ GRÁFICA
    // ---------------------------------------------------------------
    private void construirInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(12, 12));
        principal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        principal.add(crearPanelEncabezado(), BorderLayout.NORTH);
        principal.add(crearPanelCatalogo(), BorderLayout.WEST);
        principal.add(crearPanelCalculo(), BorderLayout.CENTER);
        setContentPane(principal);

        setSize(900, 520);
        setMinimumSize(new Dimension(780, 460));
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelEncabezado() {
        JPanel panel = new JPanel(new GridLayout(0, 1));

        JLabel titulo = new JLabel("Tienda Universitaria IU Digital");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitulo = new JLabel("Calculadora de descuentos");

        etiquetaEstado = new JLabel(estado.ok()
                ? "Base de datos: conectada"
                : "Base de datos: sin conexión (modo de respaldo)");
        etiquetaEstado.setForeground(estado.ok() ? COLOR_EXITO : COLOR_ERROR);

        panel.add(titulo);
        panel.add(subtitulo);
        panel.add(etiquetaEstado);
        return panel;
    }

    private JPanel crearPanelCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Catálogo"));
        panel.setPreferredSize(new Dimension(360, 0));

        listaProductos = new JList<>(catalogo.toArray(new Producto[0]));
        listaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaProductos.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean conFoco) {
                JLabel etiqueta = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, seleccionado, conFoco);
                if (valor instanceof Producto producto) {
                    etiqueta.setText("[" + producto.categoria() + "] " + producto.descripcion()
                            + " — " + FormatoMoneda.pesos(producto.getPrecioBase()));
                }
                return etiqueta;
            }
        });

        botonAgregar = new JButton("Agregar al monto");

        panel.add(new JScrollPane(listaProductos), BorderLayout.CENTER);
        panel.add(botonAgregar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelCalculo() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(crearFormulario(), BorderLayout.NORTH);

        areaResultado = new JTextArea(estado.mensaje()
                + "\n\nIngrese un monto o agregue productos y presione «Calcular Descuento».");
        areaResultado.setEditable(false);
        areaResultado.setLineWrap(true);
        areaResultado.setWrapStyleWord(true);
        areaResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane desplazamiento = new JScrollPane(areaResultado);
        desplazamiento.setBorder(BorderFactory.createTitledBorder("Resultado y mensajes"));
        panel.add(desplazamiento, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Cálculo del descuento"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        panel.add(new JLabel("Monto total ($):"), c);

        campoMonto = new JTextField(14);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campoMonto, c);

        botonCalcular = new JButton("Calcular Descuento");
        botonLimpiar = new JButton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.add(botonLimpiar);
        botones.add(botonCalcular);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        panel.add(botones, c);
        return panel;
    }

    // ---------------------------------------------------------------
    // EVENTOS
    // ---------------------------------------------------------------
    private void configurarEventos() {
        botonAgregar.addActionListener(this::alAgregar);
        botonCalcular.addActionListener(this::alCalcular);
        campoMonto.addActionListener(this::alCalcular);
        botonLimpiar.addActionListener(this::alLimpiar);
    }

    /** Suma el precio del producto seleccionado al monto que haya en el campo de texto. */
    private void alAgregar(ActionEvent evento) {
        Producto seleccionado = listaProductos.getSelectedValue();
        if (seleccionado == null) {
            agregarLinea("Seleccione un producto del catálogo.");
            return;
        }
        Double actual = leerMonto(true);
        if (actual == null) {
            return;
        }
        campoMonto.setText(formatoPlano(actual + seleccionado.getPrecioBase()));
        agregarLinea("Agregado: " + seleccionado.descripcion()
                + " — " + FormatoMoneda.pesos(seleccionado.getPrecioBase()));
    }

    /**
     * Acción del botón «Calcular Descuento»:
     * 1) obtiene el monto del JTextField, 2) aplica la lógica lambda mediante la
     * calculadora, 3) muestra el monto final en el JTextArea y 4) registra la venta.
     */
    private void alCalcular(ActionEvent evento) {
        Double monto = leerMonto(false);
        if (monto == null) {
            return;
        }

        ResultadoDescuento resultado = calculadora.calcular(monto);

        agregarLinea("----------------------------------------");
        agregarLinea("Subtotal:   " + FormatoMoneda.pesos(resultado.subtotal()));
        agregarLinea("Descuento:  " + FormatoMoneda.pesos(resultado.descuento())
                + " (" + FormatoMoneda.porcentaje(resultado.porcentajeAplicado()) + ")");
        agregarLinea("Total:      " + FormatoMoneda.pesos(resultado.total()));

        guardarVenta(resultado);
    }

    private void alLimpiar(ActionEvent evento) {
        campoMonto.setText("");
        listaProductos.clearSelection();
        campoMonto.requestFocusInWindow();
        agregarLinea("Monto reiniciado.");
    }

    // ---------------------------------------------------------------
    // UTILIDADES
    // ---------------------------------------------------------------

    private void guardarVenta(ResultadoDescuento resultado) {
        try {
            long id = ventas.guardar(resultado);
            if (id > 0) {
                agregarLinea("Venta #" + id + " registrada en la base de datos.");
            } else {
                agregarLinea("(Modo de respaldo: la venta no se registró en la base de datos.)");
            }
        } catch (SQLException e) {
            agregarLinea("ERROR al guardar la venta (SQLException): " + e.getMessage());
        }
    }

    /**
     * Lee el monto del campo de texto. Si no es válido muestra el motivo y devuelve
     * {@code null}.
     *
     * @param permitirVacio si es {@code true}, un campo vacío se interpreta como 0
     */
    private Double leerMonto(boolean permitirVacio) {
        String texto = campoMonto.getText().trim();
        if (texto.isEmpty()) {
            if (permitirVacio) {
                return 0.0;
            }
            agregarLinea("ERROR: ingrese el monto total (por ejemplo 12500).");
            return null;
        }
        try {
            double valor = Double.parseDouble(texto);
            if (!Double.isFinite(valor)) {
                agregarLinea("ERROR: «" + texto + "» no es un monto válido.");
                return null;
            }
            if (valor < 0) {
                agregarLinea("ERROR: el monto no puede ser negativo.");
                return null;
            }
            return valor;
        } catch (NumberFormatException e) {
            agregarLinea("ERROR: «" + texto + "» no es un número válido. "
                    + "Use solo dígitos y punto decimal (ej. 12500 o 12500.50).");
            return null;
        }
    }

    private String formatoPlano(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }

    private void agregarLinea(String texto) {
        areaResultado.append("\n" + texto);
        areaResultado.setCaretPosition(areaResultado.getDocument().getLength());
    }
}
