package co.edu.iudigital.tienda.vista;

import co.edu.iudigital.tienda.logica.CalculadoraDescuento;
import co.edu.iudigital.tienda.modelo.Producto;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Ventana principal de la tienda (capa de vista).
 *
 * <p>Solo construye y muestra componentes Swing; el cálculo del descuento lo
 * realiza {@link CalculadoraDescuento}, de modo que la lógica de negocio queda
 * separada de la interfaz.</p>
 */
public class VentanaDescuento extends JFrame {

    private final CalculadoraDescuento calculadora;
    private final List<Producto> catalogo;

    private JList<Producto> listaProductos;
    private JButton botonAgregar;
    private JTextField campoMonto;
    private JButton botonCalcular;
    private JButton botonLimpiar;
    private JTextArea areaResultado;

    public VentanaDescuento(CalculadoraDescuento calculadora, List<Producto> catalogo) {
        super("Tienda Universitaria IU Digital");
        this.calculadora = calculadora;
        this.catalogo = catalogo;
        construirInterfaz();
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

        panel.add(titulo);
        panel.add(subtitulo);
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

        areaResultado = new JTextArea("Ingrese un monto y presione «Calcular Descuento».");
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
}
