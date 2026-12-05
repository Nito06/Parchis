package parchis.presentacion;

import com.parchis.datos.UsuariosDataDAO;
import com.parchis.dtos.UsuarioDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana emergente de Scoreboard que muestra todos los usuarios registrados
 * en UsuariosData ordenados de arriba a abajo:
 * 1) Por mayor número de victorias.
 * 2) Por mayor cantidad de puntos acumulados totales.
 */
public class DialogoScoreboard extends JDialog {

    private final UsuariosDataDAO usuariosDAO;
    private final String usuarioResaltado;

    private JLabel lblLideres;
    private DefaultTableModel modeloVictorias;
    private DefaultTableModel modeloPuntos;
    private JTable tablaVictorias;
    private JTable tablaPuntos;

    public DialogoScoreboard(Window parent) {
        this(parent, UsuariosDataDAO.getInstancia(), SesionUsuario.getNombreUsuario());
    }

    public DialogoScoreboard(Window parent, UsuariosDataDAO usuariosDAO, String usuarioResaltado) {
        super(parent, "Parchís - Scoreboard Global (UsuariosData)", ModalityType.APPLICATION_MODAL);
        this.usuariosDAO = usuariosDAO;
        this.usuarioResaltado = usuarioResaltado;

        initComponents();
        recargarDatos();

        setSize(800, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        getContentPane().setLayout(new BorderLayout(10, 10));

        // Cabecera
        JPanel pnlHeader = new JPanel(new BorderLayout(4, 4));
        pnlHeader.setBackground(new Color(15, 23, 42));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblTitulo = new JLabel("SCOREBOARD GLOBAL DE JUGADORES", IconosElementos.cargar("Icono_Trofeo.png", 24), SwingConstants.CENTER);
        lblTitulo.setIconTextGap(10);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);
        pnlHeader.add(lblTitulo, BorderLayout.NORTH);

        lblLideres = new JLabel("Cargando clasificaciones...", SwingConstants.CENTER);
        lblLideres.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblLideres.setForeground(new Color(253, 224, 71));
        pnlHeader.add(lblLideres, BorderLayout.SOUTH);

        getContentPane().add(pnlHeader, BorderLayout.NORTH);

        // Panel central con las dos tablas ordenadas de arriba a abajo
        JPanel pnlTablas = new JPanel(new GridLayout(2, 1, 0, 10));
        pnlTablas.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        String[] columnas = {"Pos", "ID", "Usuario (Nombre)", "Logins", "Partidas", "Victorias", "Puntos Acumulados"};

        modeloVictorias = crearModeloSoloLectura(columnas);
        tablaVictorias = crearTablaEstilizada(modeloVictorias);
        JPanel pnlVic = new JPanel(new BorderLayout(4, 4));
        pnlVic.setBorder(BorderFactory.createLineBorder(new Color(37, 99, 235), 2, true));
        JLabel lblTitVic = new JLabel("Ranking por Mayor Número de Victorias (de arriba a abajo)",
                IconosElementos.cargar("Icono_Medalla.png", 18), SwingConstants.LEFT);
        lblTitVic.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitVic.setForeground(new Color(30, 64, 175));
        lblTitVic.setBorder(BorderFactory.createEmptyBorder(6, 10, 2, 10));
        pnlVic.add(lblTitVic, BorderLayout.NORTH);
        pnlVic.add(new JScrollPane(tablaVictorias), BorderLayout.CENTER);

        modeloPuntos = crearModeloSoloLectura(columnas);
        tablaPuntos = crearTablaEstilizada(modeloPuntos);
        JPanel pnlPts = new JPanel(new BorderLayout(4, 4));
        pnlPts.setBorder(BorderFactory.createLineBorder(new Color(22, 163, 74), 2, true));
        JLabel lblTitPts = new JLabel("Ranking por Mayor Cantidad de Puntos Acumulados (de arriba a abajo)",
                IconosElementos.cargar("Icono_Estrella.png", 18), SwingConstants.LEFT);
        lblTitPts.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitPts.setForeground(new Color(21, 128, 61));
        lblTitPts.setBorder(BorderFactory.createEmptyBorder(6, 10, 2, 10));
        pnlPts.add(lblTitPts, BorderLayout.NORTH);
        pnlPts.add(new JScrollPane(tablaPuntos), BorderLayout.CENTER);

        pnlTablas.add(pnlVic);
        pnlTablas.add(pnlPts);
        getContentPane().add(pnlTablas, BorderLayout.CENTER);

        // Botonera inferior
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        JButton btnActualizar = new JButton("Actualizar", IconosElementos.cargar("Icono_Actualizar.png", 16));
        btnActualizar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnActualizar.addActionListener(e -> recargarDatos());

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCerrar.setBackground(new Color(30, 41, 59));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setPreferredSize(new Dimension(110, 34));
        btnCerrar.addActionListener(e -> dispose());

        pnlFooter.add(btnActualizar);
        pnlFooter.add(btnCerrar);
        getContentPane().add(pnlFooter, BorderLayout.SOUTH);
    }

    private DefaultTableModel crearModeloSoloLectura(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable crearTablaEstilizada(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);

        int[] anchos = {45, 50, 210, 75, 85, 85, 145};
        for (int i = 0; i < anchos.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                setHorizontalAlignment(col == 2 ? SwingConstants.LEFT : SwingConstants.CENTER);

                if (!isSelected) {
                    String nombreCelda = String.valueOf(tbl.getValueAt(row, 2));
                    boolean esActual = usuarioResaltado != null && !usuarioResaltado.isBlank()
                            && nombreCelda.equalsIgnoreCase(usuarioResaltado);
                    if (row == 0) {
                        c.setBackground(new Color(254, 249, 195));
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (esActual) {
                        c.setBackground(new Color(219, 234, 254));
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    }
                    c.setForeground(new Color(15, 23, 42));
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        return table;
    }

    /**
     * Recarga los datos desde SQLite UsuariosData para ambas tablas ordenadas.
     */
    public final void recargarDatos() {
        List<UsuarioDTO> porVictorias = usuariosDAO.obtenerTodosOrdenadosPorVictorias();
        List<UsuarioDTO> porPuntos = usuariosDAO.obtenerTodosOrdenadosPorPuntos();

        llenarModelo(modeloVictorias, porVictorias);
        llenarModelo(modeloPuntos, porPuntos);

        String liderVic = porVictorias.isEmpty() ? "-"
                : porVictorias.get(0).getNombre() + " (" + porVictorias.get(0).getNumeroVictorias() + " vic.)";
        String liderPts = porPuntos.isEmpty() ? "-"
                : porPuntos.get(0).getNombre() + " (" + porPuntos.get(0).getPuntosAcumulados() + " pts)";
        lblLideres.setText("<html>"
                + IconosElementos.imgHtml("Icono_Medalla.png", 15)
                + "<b>Más Victorias:</b> " + liderVic
                + "&nbsp;&nbsp;|&nbsp;&nbsp;"
                + IconosElementos.imgHtml("Icono_Estrella.png", 15)
                + "<b>Más Puntos:</b> " + liderPts
                + "</html>");
    }

    private void llenarModelo(DefaultTableModel modelo, List<UsuarioDTO> usuarios) {
        modelo.setRowCount(0);
        int pos = 1;
        for (UsuarioDTO u : usuarios) {
            modelo.addRow(new Object[]{
                pos++,
                u.getId(),
                u.getNombre(),
                u.getNumeroLogin(),
                u.getNumeroPartidas(),
                u.getNumeroVictorias(),
                u.getPuntosAcumulados()
            });
        }
    }
}
