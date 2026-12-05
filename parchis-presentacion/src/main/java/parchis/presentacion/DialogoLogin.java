package parchis.presentacion;

import com.parchis.datos.UsuariosDataDAO;
import com.parchis.dtos.UsuarioDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Ventana emergente de Login y Registro previo a la pantalla principal de Parchís.
 * Valida y persiste usuarios en la base de datos SQL UsuariosData.
 */
public class DialogoLogin extends JDialog {

    private final UsuariosDataDAO usuariosDAO;
    private UsuarioDTO usuarioAutenticado;

    private JTabbedPane tabbedPane;

    // Login
    private JTextField txtUsuarioLogin;
    private JPasswordField txtPassLogin;
    private JLabel lblEstadoLogin;
    private JButton btnEntrar;

    // Registro
    private JTextField txtUsuarioReg;
    private JPasswordField txtPassReg;
    private JPasswordField txtConfirmPassReg;
    private JLabel lblEstadoReg;
    private JButton btnRegistrar;

    public DialogoLogin(Frame parent) {
        this(parent, UsuariosDataDAO.getInstancia());
    }

    public DialogoLogin(Frame parent, UsuariosDataDAO usuariosDAO) {
        super(parent, "Parchís - Iniciar Sesión / Registro", true);
        this.usuariosDAO = usuariosDAO;
        initComponents();
        setSize(480, 390);
        setResizable(false);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void initComponents() {
        getContentPane().setLayout(new BorderLayout(8, 8));

        // Cabecera
        JPanel pnlHeader = new JPanel(new BorderLayout(4, 4));
        pnlHeader.setBackground(new Color(30, 41, 59));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel lblTitulo = new JLabel("PARCHÍS - ACCESO DE USUARIO", IconosElementos.cargar("Icono_Dado.png", 24), SwingConstants.CENTER);
        lblTitulo.setIconTextGap(10);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);
        pnlHeader.add(lblTitulo, BorderLayout.NORTH);

        JLabel lblSub = new JLabel("Inicia sesión o regístrate para guardar tus partidas y estadísticas", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));
        pnlHeader.add(lblSub, BorderLayout.SOUTH);

        getContentPane().add(pnlHeader, BorderLayout.NORTH);

        // Pestañas Login / Registro
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Iniciar Sesión", IconosElementos.cargar("Icono_Llave.png", 16), crearPanelLogin());
        tabbedPane.addTab("Registrarse", IconosElementos.cargar("Icono_Registro.png", 16), crearPanelRegistro());
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0 && btnEntrar != null) {
                getRootPane().setDefaultButton(btnEntrar);
            } else if (tabbedPane.getSelectedIndex() == 1 && btnRegistrar != null) {
                getRootPane().setDefaultButton(btnRegistrar);
            }
        });

        getContentPane().add(tabbedPane, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnEntrar);
    }

    private JPanel crearPanelLogin() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 14, 24));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.35;
        JLabel lblUser = new JLabel("Usuario (Nombre):");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblUser, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        txtUsuarioLogin = new JTextField();
        txtUsuarioLogin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(txtUsuarioLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.35;
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblPass, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        txtPassLogin = new JPasswordField();
        txtPassLogin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(txtPassLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel lblHint = new JLabel("Usuario inicial creado en BD: admin / admin", SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(new Color(100, 116, 139));
        form.add(lblHint, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new BorderLayout(6, 6));
        lblEstadoLogin = new JLabel(" ", SwingConstants.CENTER);
        lblEstadoLogin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstadoLogin.setForeground(new Color(220, 38, 38));
        pnlFooter.add(lblEstadoLogin, BorderLayout.NORTH);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        btnEntrar = new JButton("Entrar");
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEntrar.setBackground(new Color(37, 99, 235));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setPreferredSize(new Dimension(150, 38));
        btnEntrar.addActionListener(e -> accionarLogin());

        JButton btnSalir = new JButton("Salir");
        btnSalir.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnSalir.setPreferredSize(new Dimension(100, 38));
        btnSalir.addActionListener(e -> {
            usuarioAutenticado = null;
            dispose();
        });

        pnlBotones.add(btnEntrar);
        pnlBotones.add(btnSalir);
        pnlFooter.add(pnlBotones, BorderLayout.SOUTH);

        panel.add(pnlFooter, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        JLabel lblUser = new JLabel("Usuario (Nombre):");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblUser, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        txtUsuarioReg = new JTextField();
        txtUsuarioReg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(txtUsuarioReg, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.4;
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblPass, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        txtPassReg = new JPasswordField();
        txtPassReg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(txtPassReg, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.4;
        JLabel lblConf = new JLabel("Confirmar Contraseña:");
        lblConf.setFont(new Font("Segoe UI", Font.BOLD, 13));
        form.add(lblConf, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        txtConfirmPassReg = new JPasswordField();
        txtConfirmPassReg.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        form.add(txtConfirmPassReg, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new BorderLayout(6, 6));
        lblEstadoReg = new JLabel("El ID de usuario se generará automáticamente al registrarse.", SwingConstants.CENTER);
        lblEstadoReg.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblEstadoReg.setForeground(new Color(71, 85, 105));
        pnlFooter.add(lblEstadoReg, BorderLayout.NORTH);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        btnRegistrar = new JButton("Registrar Usuario");
        btnRegistrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegistrar.setBackground(new Color(22, 163, 74));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setPreferredSize(new Dimension(175, 38));
        btnRegistrar.addActionListener(e -> accionarRegistro());

        JButton btnVolverLogin = new JButton("Volver a Login");
        btnVolverLogin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnVolverLogin.setPreferredSize(new Dimension(130, 38));
        btnVolverLogin.addActionListener(e -> tabbedPane.setSelectedIndex(0));

        pnlBotones.add(btnRegistrar);
        pnlBotones.add(btnVolverLogin);
        pnlFooter.add(pnlBotones, BorderLayout.SOUTH);

        panel.add(pnlFooter, BorderLayout.SOUTH);
        return panel;
    }

    private void accionarLogin() {
        String nombre = txtUsuarioLogin.getText().trim();
        String pass = new String(txtPassLogin.getPassword());

        if (nombre.isEmpty() || pass.isEmpty()) {
            lblEstadoLogin.setText("Ingresa tu usuario y contraseña.");
            return;
        }

        try {
            UsuarioDTO u = usuariosDAO.autenticar(nombre, pass);
            if (u == null) {
                lblEstadoLogin.setText("Usuario o contraseña incorrectos.");
                txtPassLogin.setText("");
                txtPassLogin.requestFocusInWindow();
                return;
            }
            this.usuarioAutenticado = u;
            SesionUsuario.setUsuarioActual(u);
            dispose();
        } catch (Exception ex) {
            lblEstadoLogin.setText("Error de base de datos: " + ex.getMessage());
        }
    }

    private void accionarRegistro() {
        String nombre = txtUsuarioReg.getText().trim();
        String pass = new String(txtPassReg.getPassword());
        String confirm = new String(txtConfirmPassReg.getPassword());

        try {
            UsuarioDTO nuevo = usuariosDAO.registrar(nombre, pass, confirm);
            JOptionPane.showMessageDialog(
                    this,
                    "Usuario '" + nuevo.getNombre() + "' registrado correctamente en UsuariosData.\n"
                    + "ID autogenerado: #" + nuevo.getId() + "\n\n"
                    + "Ahora inicia sesión con tu cuenta.",
                    "Registro Exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );
            txtUsuarioReg.setText("");
            txtPassReg.setText("");
            txtConfirmPassReg.setText("");
            lblEstadoReg.setForeground(new Color(22, 163, 74));
            lblEstadoReg.setText("Registrado con ID #" + nuevo.getId());

            txtUsuarioLogin.setText(nuevo.getNombre());
            txtPassLogin.setText("");
            lblEstadoLogin.setText(" ");
            tabbedPane.setSelectedIndex(0);
            txtPassLogin.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            lblEstadoReg.setForeground(new Color(220, 38, 38));
            lblEstadoReg.setText(ex.getMessage());
        } catch (Exception ex) {
            lblEstadoReg.setForeground(new Color(220, 38, 38));
            lblEstadoReg.setText("Error al registrar: " + ex.getMessage());
        }
    }

    public UsuarioDTO getUsuarioAutenticado() {
        return usuarioAutenticado;
    }

    /**
     * Muestra el diálogo modal de login y retorna el usuario autenticado,
     * o null si el usuario canceló/cerró la ventana.
     */
    public static UsuarioDTO solicitarLogin(Frame parent) {
        DialogoLogin dialogo = new DialogoLogin(parent);
        dialogo.setVisible(true);
        return dialogo.getUsuarioAutenticado();
    }
}
