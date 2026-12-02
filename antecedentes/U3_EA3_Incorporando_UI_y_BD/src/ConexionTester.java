import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Esta es una aplicación de escritorio que nospermite ingresar la configuración de una
 * base de datos y probar la conexión mediante JDBC.
 */
public class ConexionTester extends JFrame {

    private static final Color COLOR_EXITO = new Color(0, 128, 0);
    private static final Color COLOR_ERROR = Color.RED;

    private JTextField campoUrl;
    private JTextField campoUsuario;
    private JPasswordField campoContrasena;
    private JButton botonProbar;
    private JTextArea areaResultado;

    public ConexionTester() {
        super("Probador de conexión a base de datos");
        construirInterfaz();
        configurarEventos();
    }

    // ---------------------------------------------------------------
    // 1. CONSTRUCCIÓN DE LA INTERFAZ GRÁFICA
    // ---------------------------------------------------------------
    private void construirInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(crearPanelFormulario(), BorderLayout.NORTH);
        add(crearPanelResultado(), BorderLayout.CENTER);

        setSize(560, 380);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        campoUrl = new JTextField("jdbc:sqlite:inventario.db");
        campoUsuario = new JTextField();
        campoContrasena = new JPasswordField();
        botonProbar = new JButton("Probar conexión");

        panel.add(new JLabel("URL de conexión:"));
        panel.add(campoUrl);
        panel.add(new JLabel("Usuario (vacío si es SQLite):"));
        panel.add(campoUsuario);
        panel.add(new JLabel("Contraseña (vacío si es SQLite):"));
        panel.add(campoContrasena);
        panel.add(new JLabel(""));
        panel.add(botonProbar);

        return panel;
    }

    private JPanel crearPanelResultado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setLineWrap(true);
        areaResultado.setWrapStyleWord(true);
        areaResultado.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));

        panel.add(new JScrollPane(areaResultado), BorderLayout.CENTER);
        return panel;
    }

    // ---------------------------------------------------------------
    // 2. EVENTOS
    // ---------------------------------------------------------------
    private void configurarEventos() {
        botonProbar.addActionListener(this::alPresionarProbar);
    }

    private void alPresionarProbar(ActionEvent evento) {
        String url = campoUrl.getText().trim();
        String usuario = campoUsuario.getText().trim();
        String contrasena = new String(campoContrasena.getPassword());

        probarConexion(url, usuario, contrasena);
    }

    // ---------------------------------------------------------------
    // 3. LÓGICA DE CONEXIÓN JDBC + MANEJO DE EXCEPCIONES
    // ---------------------------------------------------------------
    private void probarConexion(String url, String usuario, String contrasena) {
        if (url.isEmpty()) {
            mostrarMensaje("Debe ingresar la URL de conexión.", COLOR_ERROR);
            return;
        }

        try {
            // Carga del driver (falla -> ClassNotFoundException)
            cargarDriver(url);

            // try-with-resources: la conexión se cierra sola, con éxito o error
            try (Connection conexion = obtenerConexion(url, usuario, contrasena)) {
                mostrarMensaje("Conexión exitosa\n"
                        + "Base de datos: " + conexion.getMetaData().getDatabaseProductName()
                        + "\nURL: " + url, COLOR_EXITO);
            }

        } catch (ClassNotFoundException e) {
            mostrarMensaje("Fallo del driver: no se encontró la clase del driver JDBC.\n"
                    + "Verifique que el .jar esté en el classpath.\n"
                    + "Detalle técnico: " + e.getMessage(), COLOR_ERROR);

        } catch (SQLException e) {
            mostrarMensaje("Fallo de conexión\n"
                    + "Detalle técnico: " + e.getMessage(), COLOR_ERROR);
        }
    }

    private Connection obtenerConexion(String url, String usuario, String contrasena)
            throws SQLException {
        if (usuario.isEmpty() && contrasena.isEmpty()) {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    private void cargarDriver(String url)
            throws ClassNotFoundException, SQLException {

        String driver = obtenerNombreDriver(url);

        if (driver == null) {
            throw new SQLException(
                    "El tipo de base de datos no es compatible."
            );
        }

        Class.forName(driver);
    }

    private String obtenerNombreDriver(String url) {
        if (url.startsWith("jdbc:sqlite:"))     return "org.sqlite.JDBC";
        if (url.startsWith("jdbc:mysql:"))      return "com.mysql.cj.jdbc.Driver";
        if (url.startsWith("jdbc:postgresql:")) return "org.postgresql.Driver";
        return null;
    }

    // ---------------------------------------------------------------
    // 4. UTILIDADES
    // ---------------------------------------------------------------
    private void mostrarMensaje(String mensaje, Color color) {
        areaResultado.setForeground(color);
        areaResultado.setText(mensaje);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConexionTester().setVisible(true));
    }
}