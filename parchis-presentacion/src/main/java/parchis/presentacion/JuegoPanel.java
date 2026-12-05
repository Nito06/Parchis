package parchis.presentacion;

import com.parchis.datos.UsuariosDataDAO;
import com.parchis.dtos.EventoDTO;
import com.parchis.dtos.JugadorDTO;
import com.parchis.dtos.MovimientoDTO;
import com.parchis.dtos.ResultadoJugadorDTO;
import com.parchis.dtos.ResumenPartidaDTO;
import com.parchis.dtos.TipoEvento;
import com.parchis.dtos.UsuarioDTO;
import com.parchis.eventos.EventClient;
import java.awt.Color;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Panel principal de la partida de Parchís.
 * Integra el TableroPanel interactivo con animaciones por hilos,
 * control de turnos, tirada de dados y soporte para jugador humano y rivales.
 */
public class JuegoPanel extends javax.swing.JPanel {

    // Control del Juego
    private int turnoActual = 0;
    private int valorDado = 0;
    private boolean yaLanzoDado = false;

    // Control de Jugadores Activos
    private int numeroJugadoresTotales = 4;
    private String colorHumano = "Rojo";
    private int indiceHumano = 0;
    private final boolean[] jugadorActivo = new boolean[4]; // [0=Rojo, 1=Verde, 2=Azul, 3=Amarillo]

    // Control de Partida en Red (Arquitectura Basada en Eventos)
    private final String instanceId = UUID.randomUUID().toString();
    private String partidaId = "LOCAL-" + UUID.randomUUID();
    private boolean modoEnRed = false;
    private boolean esHost = false;
    private String miNombre = "Jugador";
    private String codigoSala = "SALA-01";
    private EventClient eventClient;
    private int miIndiceJugador = 0;
    private volatile boolean partidaFinalizada = false;
    private volatile boolean estadisticasGuardadas = false;
    private final String[] nombresPorIndice = {"Rojo", "Verde", "Azul", "Amarillo"};
    private final boolean[] jugadorEsHumanoRed = new boolean[4];
    private final int[] idUsuarioPorIndice = new int[4];
    private DialogoScoreboard dialogoScoreboardAbierto;

    public JuegoPanel() {
        initComponents();
        configurarTablero();

        // Inicialización por defecto en caso de abrirse directamente
        if (colorHumano == null) {
            inicializarJuego(4, "Rojo");
        }
    }

    private void configurarTablero() {
        tableroPanel.setTableroListener(new TableroPanel.TableroListener() {
            @Override
            public void onMovimientoFinalizado() {
                if (!partidaFinalizada) {
                    actualizarEstadoFichas();
                    cambiarTurno();
                }
            }

            @Override
            public void onFichaMovidaLocal(int jugador, int idFicha, int pasos) {
                if (!partidaFinalizada && modoEnRed && eventClient != null) {
                    MovimientoDTO mov = new MovimientoDTO(jugador, idFicha, pasos);
                    EventoDTO evento = new EventoDTO(
                            TipoEvento.FICHA_MOVIDA,
                            miNombre,
                            codigoSala,
                            mov
                    );
                    evento.setEmisorId(instanceId);
                    eventClient.publicarEvento(evento);
                }
            }

            @Override
            public void onMensaje(String mensaje) {
                lblMensaje.setText(mensaje);
            }

            @Override
            public void onFichaComida(String jugadorComedor, String jugadorComido) {
                lblMensaje.setText("¡" + jugadorComedor + " se comió una ficha de " + jugadorComido + "!");
                if (!partidaFinalizada && modoEnRed && eventClient != null) {
                    EventoDTO evento = new EventoDTO(
                            TipoEvento.FICHA_COMIDA,
                            miNombre,
                            codigoSala,
                            jugadorComedor + " comió una ficha de " + jugadorComido
                    );
                    evento.setEmisorId(instanceId);
                    eventClient.publicarEvento(evento);
                }
            }

            @Override
            public void onVictoria(String jugadorGanador) {
                manejarFinDePartida(jugadorGanador);
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tableroPanel = new TableroPanel();
        lblTituloTurno = new javax.swing.JLabel();
        lblNombreTurno = new javax.swing.JLabel();
        lblDADO = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        btnLanzarDado = new javax.swing.JButton();
        lblTituloJugadores = new javax.swing.JLabel();
        lblEstadoRojo = new javax.swing.JLabel();
        lblEstadoVerde = new javax.swing.JLabel();
        lblEstadoAzul = new javax.swing.JLabel();
        lblEstadoAmarillo = new javax.swing.JLabel();
        lblMensaje = new javax.swing.JLabel();
        btnVolverMenu = new javax.swing.JButton();
        btnSimularVictoria = new javax.swing.JButton();

        lblTituloTurno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblTituloTurno.setText("TURNO ACTUAL");

        lblNombreTurno.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblNombreTurno.setText("JUGADOR ROJO");

        lblDADO.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblDADO.setText("DADO");

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Elementos/Dado_1.png"))); // NOI18N

        btnLanzarDado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLanzarDado.setText("Lanzar Dado");
        btnLanzarDado.addActionListener(this::btnLanzarDadoActionPerformed);

        lblTituloJugadores.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblTituloJugadores.setText("JUGADORES");

        lblEstadoRojo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstadoRojo.setText("Rojo: 4 Fichas");

        lblEstadoVerde.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstadoVerde.setText("Verde: 4 Fichas");

        lblEstadoAzul.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstadoAzul.setText("Azul: 4 fichas");

        lblEstadoAmarillo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstadoAmarillo.setText("Amarillo: 4 Fichas");

        lblMensaje.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblMensaje.setText("Lanza el dado para comenzar");

        btnVolverMenu.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnVolverMenu.setText("Volver al Menu");
        btnVolverMenu.addActionListener(this::btnVolverMenuActionPerformed);

        btnSimularVictoria.setText("");
        btnSimularVictoria.setOpaque(false);
        btnSimularVictoria.setContentAreaFilled(false);
        btnSimularVictoria.setBorderPainted(false);
        btnSimularVictoria.setFocusPainted(false);
        btnSimularVictoria.setFocusable(false);
        btnSimularVictoria.addActionListener(this::btnSimularVictoriaActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tableroPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblTituloTurno))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(70, 70, 70)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblEstadoAzul)
                                    .addComponent(lblEstadoVerde)
                                    .addComponent(lblEstadoAmarillo)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(lblEstadoRojo))))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(92, 92, 92)
                                        .addComponent(lblDADO))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(64, 64, 64)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(btnLanzarDado)
                                            .addComponent(jLabel1)
                                            .addComponent(lblTituloJugadores)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(btnVolverMenu)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(btnSimularVictoria, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                                .addGap(0, 15, Short.MAX_VALUE)))
                        .addContainerGap(14, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(55, 55, 55)
                        .addComponent(lblNombreTurno)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(lblTituloTurno)
                        .addGap(40, 40, 40)
                        .addComponent(lblNombreTurno)
                        .addGap(26, 26, 26)
                        .addComponent(lblDADO)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(btnLanzarDado)
                        .addGap(26, 26, 26)
                        .addComponent(lblTituloJugadores)
                        .addGap(18, 18, 18)
                        .addComponent(lblEstadoRojo)
                        .addGap(18, 18, 18)
                        .addComponent(lblEstadoVerde)
                        .addGap(18, 18, 18)
                        .addComponent(lblEstadoAzul))
                    .addComponent(tableroPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblEstadoAmarillo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnVolverMenu)
                    .addComponent(lblMensaje)
                    .addComponent(btnSimularVictoria, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(32, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnLanzarDadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLanzarDadoActionPerformed
        lanzarDadoYProcesar();
    }//GEN-LAST:event_btnLanzarDadoActionPerformed

    private void lanzarDadoYProcesar() {
        if (partidaFinalizada) return;
        btnLanzarDado.setEnabled(false);
        lblMensaje.setText("Lanzando dado...");

        try {
            jLabel1.setIcon(new ImageIcon(getClass().getResource("/Elementos/Girando_Dado.png")));
        } catch (Exception ignored) {}

        Timer timer = new Timer(500, evt -> {
            if (partidaFinalizada) {
                ((Timer) evt.getSource()).stop();
                return;
            }
            valorDado = (int) (Math.random() * 6) + 1;
            try {
                String ruta = "/Elementos/Dado_" + valorDado + ".png";
                jLabel1.setIcon(new ImageIcon(getClass().getResource(ruta)));
            } catch (Exception ignored) {}

            yaLanzoDado = true;

            if (modoEnRed && eventClient != null) {
                EventoDTO evento = new EventoDTO(
                        TipoEvento.DADO_LANZADO,
                        miNombre,
                        codigoSala,
                        valorDado
                );
                evento.setEmisorId(instanceId);
                eventClient.publicarEvento(evento);
            }

            tableroPanel.setTurno(turnoActual, valorDado);
            ((Timer) evt.getSource()).stop();
        });

        timer.setRepeats(false);
        timer.start();
    }

    private void btnVolverMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverMenuActionPerformed
        if (modoEnRed && eventClient != null) {
            eventClient.desconectar();
        }
        Window ventanaActual = SwingUtilities.getWindowAncestor(this);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
        new ParchisFames().setVisible(true);
    }//GEN-LAST:event_btnVolverMenuActionPerformed

    private void btnSimularVictoriaActionPerformed(java.awt.event.ActionEvent evt) {
        if (partidaFinalizada) return;
        int idxGanador = modoEnRed ? miIndiceJugador : indiceHumano;
        if (idxGanador < 0 || idxGanador >= 4) {
            idxGanador = 0;
        }
        manejarFinDePartida(TableroPanel.NOMBRES_JUGADORES[idxGanador]);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLanzarDado;
    private javax.swing.JButton btnSimularVictoria;
    private javax.swing.JButton btnVolverMenu;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel lblDADO;
    private javax.swing.JLabel lblEstadoAmarillo;
    private javax.swing.JLabel lblEstadoAzul;
    private javax.swing.JLabel lblEstadoRojo;
    private javax.swing.JLabel lblEstadoVerde;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblNombreTurno;
    private TableroPanel tableroPanel;
    private javax.swing.JLabel lblTituloJugadores;
    private javax.swing.JLabel lblTituloTurno;
    // End of variables declaration//GEN-END:variables

    private void configurarJugadoresActivos() {
        for (int i = 0; i < 4; i++) jugadorActivo[i] = false;

        indiceHumano = colorToIndice(colorHumano);
        jugadorActivo[indiceHumano] = true;

        if (numeroJugadoresTotales == 2) {
            jugadorActivo[(indiceHumano + 2) % 4] = true;
        } else if (numeroJugadoresTotales == 3) {
            jugadorActivo[(indiceHumano + 1) % 4] = true;
            jugadorActivo[(indiceHumano + 2) % 4] = true;
        } else {
            for (int i = 0; i < 4; i++) jugadorActivo[i] = true;
        }

        tableroPanel.configurarPartida(numeroJugadoresTotales, colorHumano);
        actualizarEstadoFichas();
    }

    public void inicializarJuego(int numJugadores, String colorElegido) {
        this.partidaFinalizada = false;
        this.estadisticasGuardadas = false;
        this.partidaId = "LOCAL-" + UUID.randomUUID();
        this.modoEnRed = false;
        this.numeroJugadoresTotales = numJugadores;
        this.colorHumano = colorElegido;
        this.miNombre = SesionUsuario.getNombreUsuario();

        configurarJugadoresActivos();

        for (int i = 0; i < 4; i++) {
            jugadorEsHumanoRed[i] = false;
            idUsuarioPorIndice[i] = 0;
            if (i == indiceHumano) {
                nombresPorIndice[i] = this.miNombre;
                idUsuarioPorIndice[i] = SesionUsuario.getIdUsuario();
            } else {
                nombresPorIndice[i] = "Bot " + TableroPanel.NOMBRES_JUGADORES[i];
            }
        }
        actualizarEstadoFichas();
        turnoActual = indiceHumano;

        prepararTurno();
    }

    public void inicializarJuegoEnRed(String miColor, String nombreJugador, EventClient client, boolean esHost, String sala, List<String> coloresActivos) {
        inicializarJuegoEnRed(miColor, nombreJugador, client, esHost, sala, coloresActivos,
                "RED-" + sala + "-" + System.currentTimeMillis(), null);
    }

    public void inicializarJuegoEnRed(String miColor, String nombreJugador, EventClient client, boolean esHost,
                                      String sala, List<String> coloresActivos,
                                      String partidaId, List<JugadorDTO> jugadoresSala) {
        this.partidaFinalizada = false;
        this.estadisticasGuardadas = false;
        this.partidaId = (partidaId != null && !partidaId.isBlank()) ? partidaId : ("RED-" + UUID.randomUUID());
        this.modoEnRed = true;
        this.esHost = esHost;
        this.miNombre = (nombreJugador != null && !nombreJugador.isBlank()) ? nombreJugador : SesionUsuario.getNombreUsuario();
        this.codigoSala = (sala != null && !sala.isBlank()) ? sala : "SALA-01";
        this.eventClient = client;
        this.colorHumano = miColor;

        for (int i = 0; i < 4; i++) {
            jugadorActivo[i] = false;
            jugadorEsHumanoRed[i] = false;
            idUsuarioPorIndice[i] = 0;
            nombresPorIndice[i] = TableroPanel.NOMBRES_JUGADORES[i];
        }

        if (coloresActivos != null && !coloresActivos.isEmpty()) {
            this.numeroJugadoresTotales = coloresActivos.size();
            for (String c : coloresActivos) {
                int idx = colorToIndice(c);
                if (idx >= 0 && idx < 4) jugadorActivo[idx] = true;
            }
        } else {
            this.numeroJugadoresTotales = 2;
            int idxHum = colorToIndice(miColor);
            jugadorActivo[idxHum] = true;
            jugadorActivo[(idxHum + 2) % 4] = true;
        }

        this.indiceHumano = colorToIndice(miColor);
        this.miIndiceJugador = this.indiceHumano;
        nombresPorIndice[this.miIndiceJugador] = this.miNombre;
        idUsuarioPorIndice[this.miIndiceJugador] = SesionUsuario.getIdUsuario();
        jugadorEsHumanoRed[this.miIndiceJugador] = true;

        if (jugadoresSala != null) {
            for (JugadorDTO j : jugadoresSala) {
                if (j == null || j.getColor() == null) continue;
                int idx = colorToIndice(j.getColor());
                if (idx >= 0 && idx < 4) {
                    jugadorActivo[idx] = true;
                    jugadorEsHumanoRed[idx] = true;
                    if (j.getNombre() != null && !j.getNombre().isBlank()) {
                        nombresPorIndice[idx] = j.getNombre();
                    }
                    if (j.getIdUsuario() > 0) {
                        idUsuarioPorIndice[idx] = j.getIdUsuario();
                    }
                }
            }
        }

        tableroPanel.configurarPartidaConJugadores(jugadorActivo);
        actualizarEstadoFichas();

        if (this.eventClient != null) {
            this.eventClient.suscribir(this::procesarEventoRed);
        }

        // El primer turno es el del primer jugador activo (usualmente 0=Rojo)
        turnoActual = 0;
        while (!jugadorActivo[turnoActual]) {
            turnoActual = (turnoActual + 1) % 4;
        }

        prepararTurno();
    }

    public void manejarFinDePartida(String jugadorGanador) {
        if (partidaFinalizada) return;
        this.partidaFinalizada = true;
        tableroPanel.setPartidaFinalizada(true);
        btnLanzarDado.setEnabled(false);

        int indiceGanador = resolverIndiceGanador(jugadorGanador);
        String colorGanador = TableroPanel.NOMBRES_JUGADORES[indiceGanador];
        String nombreGanador = nombresPorIndice[indiceGanador];

        lblMensaje.setText("¡¡VICTORIA!! " + nombreGanador + " (" + colorGanador + ") ha ganado.");

        List<ResultadoJugadorDTO> resultados = construirResultadosPartida(indiceGanador);
        guardarYSincronizarResultados(indiceGanador, nombreGanador, colorGanador, resultados);

        if (modoEnRed && eventClient != null) {
            EventoDTO eventoFin = new EventoDTO(
                    TipoEvento.PARTIDA_FINALIZADA,
                    miNombre,
                    codigoSala,
                    colorGanador
            );
            eventoFin.setEmisorId(instanceId);
            eventClient.publicarEvento(eventoFin);
        }

        StringBuilder resumenTexto = new StringBuilder();
        resumenTexto.append("¡¡PARTIDA FINALIZADA!!\n\n");
        resumenTexto.append("Ganador: ").append(nombreGanador).append(" (").append(colorGanador).append(")\n\n");
        resumenTexto.append("Puntos obtenidos en esta partida:\n");
        for (ResultadoJugadorDTO r : resultados) {
            resumenTexto.append(" • ").append(r.getNombre()).append(" (").append(r.getColor()).append("): ")
                    .append(r.getPuntosObtenidos()).append(" pts")
                    .append(r.isGano() ? " [GANADOR]" : "")
                    .append("\n");
        }
        resumenTexto.append("\n¿Qué deseas hacer?");

        final String mensajeFinal = resumenTexto.toString();

        SwingUtilities.invokeLater(() -> {
            while (true) {
                String[] opciones = {"Ver Scoreboard", "Jugar de nuevo", "Volver al Menú", "Salir"};
                int seleccion = javax.swing.JOptionPane.showOptionDialog(
                        JuegoPanel.this,
                        mensajeFinal,
                        "Fin de la partida - ¡Victoria!",
                        javax.swing.JOptionPane.DEFAULT_OPTION,
                        javax.swing.JOptionPane.INFORMATION_MESSAGE,
                        IconosElementos.cargar("Icono_Trofeo.png", 32),
                        opciones,
                        opciones[0]
                );

                if (seleccion == 0) {
                    Window ventanaActual = SwingUtilities.getWindowAncestor(JuegoPanel.this);
                    dialogoScoreboardAbierto = new DialogoScoreboard(ventanaActual);
                    dialogoScoreboardAbierto.setVisible(true);
                    dialogoScoreboardAbierto = null;
                    continue;
                } else if (seleccion == 1) {
                    // Jugar de nuevo
                    if (modoEnRed) {
                        if (eventClient != null) {
                            eventClient.desconectar();
                        }
                        Window ventanaActual = SwingUtilities.getWindowAncestor(JuegoPanel.this);
                        if (ventanaActual != null) {
                            ventanaActual.dispose();
                        }
                        new ParchisFames().setVisible(true);
                    } else {
                        inicializarJuego(numeroJugadoresTotales, colorHumano);
                    }
                    break;
                } else if (seleccion == 2) {
                    // Volver al Menú
                    if (modoEnRed && eventClient != null) {
                        eventClient.desconectar();
                    }
                    Window ventanaActual = SwingUtilities.getWindowAncestor(JuegoPanel.this);
                    if (ventanaActual != null) {
                        ventanaActual.dispose();
                    }
                    new ParchisFames().setVisible(true);
                    break;
                } else if (seleccion == 3) {
                    System.exit(0);
                    break;
                } else {
                    break;
                }
            }
        });
    }

    private int resolverIndiceGanador(String jugadorGanador) {
        if (jugadorGanador != null) {
            for (int i = 0; i < 4; i++) {
                if (jugadorActivo[i] && jugadorGanador.equalsIgnoreCase(TableroPanel.NOMBRES_JUGADORES[i])) {
                    return i;
                }
            }
            for (int i = 0; i < 4; i++) {
                if (jugadorActivo[i] && jugadorGanador.equalsIgnoreCase(nombresPorIndice[i])) {
                    return i;
                }
            }
        }
        return colorToIndice(jugadorGanador);
    }

    private List<ResultadoJugadorDTO> construirResultadosPartida(int indiceGanador) {
        List<ResultadoJugadorDTO> lista = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (!jugadorActivo[i]) continue;
            boolean gano = (i == indiceGanador);
            int puntos = tableroPanel.calcularPuntosJugador(i, gano);
            lista.add(new ResultadoJugadorDTO(
                    idUsuarioPorIndice[i],
                    nombresPorIndice[i],
                    TableroPanel.NOMBRES_JUGADORES[i],
                    puntos,
                    gano,
                    tableroPanel.getFichasCoronadas(i),
                    tableroPanel.getCapturas(i)
            ));
        }
        return lista;
    }

    private void guardarYSincronizarResultados(int indiceGanador, String nombreGanador, String colorGanador,
                                               List<ResultadoJugadorDTO> resultados) {
        if (estadisticasGuardadas) return;
        estadisticasGuardadas = true;

        UsuariosDataDAO dao = UsuariosDataDAO.getInstancia();
        if (modoEnRed) {
            for (ResultadoJugadorDTO r : resultados) {
                int idx = colorToIndice(r.getColor());
                if (jugadorEsHumanoRed[idx] || idx == miIndiceJugador) {
                    dao.registrarResultadoPartida(partidaId, r.getNombre(), r.isGano(), r.getPuntosObtenidos());
                }
            }
            SesionUsuario.refrescarDesdeBD();

            if (eventClient != null) {
                ResumenPartidaDTO resumen = new ResumenPartidaDTO(
                        partidaId,
                        nombreGanador,
                        colorGanador,
                        resultados,
                        dao.obtenerTodosOrdenadosPorPuntos()
                );
                EventoDTO evRes = new EventoDTO(
                        TipoEvento.RESULTADO_PARTIDA,
                        miNombre,
                        codigoSala,
                        resumen
                );
                evRes.setEmisorId(instanceId);
                eventClient.publicarEvento(evRes);
            }
        } else {
            boolean ganoHumano = (indiceGanador == indiceHumano);
            int puntosHumano = tableroPanel.calcularPuntosJugador(indiceHumano, ganoHumano);
            dao.registrarResultadoPartida(partidaId, miNombre, ganoHumano, puntosHumano);
            SesionUsuario.refrescarDesdeBD();
        }
    }

    private void aplicarResumenRemoto(ResumenPartidaDTO resumen) {
        if (resumen == null) return;
        UsuariosDataDAO dao = UsuariosDataDAO.getInstancia();
        if (resumen.getPartidaId() != null && resumen.getResultados() != null) {
            for (ResultadoJugadorDTO r : resumen.getResultados()) {
                if (r != null && r.getNombre() != null && !r.getNombre().isBlank()) {
                    dao.registrarResultadoPartida(resumen.getPartidaId(), r.getNombre(), r.isGano(), r.getPuntosObtenidos());
                }
            }
        }
        if (resumen.getUsuariosActualizados() != null && !resumen.getUsuariosActualizados().isEmpty()) {
            dao.sincronizarListaUsuarios(resumen.getUsuariosActualizados());
        }
        SesionUsuario.refrescarDesdeBD();
        if (dialogoScoreboardAbierto != null && dialogoScoreboardAbierto.isShowing()) {
            dialogoScoreboardAbierto.recargarDatos();
        }
    }

    public void procesarEventoRed(EventoDTO evento) {
        if (evento == null) return;
        if (evento.getEmisorId() != null) {
            if (instanceId.equals(evento.getEmisorId())) {
                return;
            }
        } else if (miNombre != null && miNombre.equals(evento.getEmisor())) {
            return; // Ya procesado localmente
        }

        SwingUtilities.invokeLater(() -> {
            switch (evento.getTipo()) {
                case DADO_LANZADO -> {
                    if (evento.getPayload() instanceof Integer dado) {
                        this.valorDado = dado;
                        try {
                            String ruta = "/Elementos/Dado_" + dado + ".png";
                            jLabel1.setIcon(new ImageIcon(getClass().getResource(ruta)));
                        } catch (Exception ignored) {}

                        lblMensaje.setText(evento.getEmisor() + " (" + TableroPanel.NOMBRES_JUGADORES[turnoActual] + ") sacó un " + dado + ".");

                        List<TableroPanel.Ficha> movibles = tableroPanel.getFichasMovibles(turnoActual, dado);
                        if (movibles.isEmpty()) {
                            lblMensaje.setText(evento.getEmisor() + " sacó un " + dado + " pero no puede mover. Pasa el turno.");
                            Timer t = new Timer(1200, e -> {
                                ((Timer) e.getSource()).stop();
                                if (!partidaFinalizada) {
                                    cambiarTurno();
                                }
                            });
                            t.setRepeats(false);
                            t.start();
                        }
                    }
                }
                case FICHA_MOVIDA -> {
                    if (evento.getPayload() instanceof MovimientoDTO mov) {
                        lblMensaje.setText(evento.getEmisor() + " movió su ficha " + (mov.getIdFicha() + 1) + " (" + mov.getPasos() + " casillas).");
                        tableroPanel.moverFichaRemota(mov.getJugador(), mov.getIdFicha(), mov.getPasos());
                    }
                }
                case FICHA_COMIDA -> {
                    lblMensaje.setText("¡" + evento.getPayload() + "!");
                }
                case RESULTADO_PARTIDA -> {
                    if (evento.getPayload() instanceof ResumenPartidaDTO resumen) {
                        aplicarResumenRemoto(resumen);
                    }
                }
                case USUARIOS_SINCRONIZADOS -> {
                    if (evento.getPayload() instanceof List<?> lista) {
                        List<UsuarioDTO> usuarios = new ArrayList<>();
                        for (Object obj : lista) {
                            if (obj instanceof UsuarioDTO u) {
                                usuarios.add(u);
                            }
                        }
                        if (!usuarios.isEmpty()) {
                            UsuariosDataDAO.getInstancia().sincronizarListaUsuarios(usuarios);
                            SesionUsuario.refrescarDesdeBD();
                            if (dialogoScoreboardAbierto != null && dialogoScoreboardAbierto.isShowing()) {
                                dialogoScoreboardAbierto.recargarDatos();
                            }
                        }
                    }
                }
                case PARTIDA_FINALIZADA -> {
                    String ganador = evento.getPayload() != null ? evento.getPayload().toString() : "Rival";
                    manejarFinDePartida(ganador);
                }
                default -> {}
            }
        });
    }

    public static int colorToIndice(String color) {
        if (color == null) return 0;
        return switch (color.toLowerCase().trim()) {
            case "verde" -> 1;
            case "azul" -> 2;
            case "amarillo" -> 3;
            default -> 0; // rojo
        };
    }

    private void actualizarEstadoFichas() {
        lblEstadoRojo.setText(nombresPorIndice[0] + " (Rojo): " + tableroPanel.getFichasEnBase(0) + " base | " + tableroPanel.getFichasCoronadas(0) + " meta");
        lblEstadoVerde.setText(nombresPorIndice[1] + " (Verde): " + tableroPanel.getFichasEnBase(1) + " base | " + tableroPanel.getFichasCoronadas(1) + " meta");
        lblEstadoAzul.setText(nombresPorIndice[2] + " (Azul): " + tableroPanel.getFichasEnBase(2) + " base | " + tableroPanel.getFichasCoronadas(2) + " meta");
        lblEstadoAmarillo.setText(nombresPorIndice[3] + " (Amarillo): " + tableroPanel.getFichasEnBase(3) + " base | " + tableroPanel.getFichasCoronadas(3) + " meta");

        // Ocultar etiquetas de jugadores inactivos
        lblEstadoRojo.setVisible(jugadorActivo[0]);
        lblEstadoVerde.setVisible(jugadorActivo[1]);
        lblEstadoAzul.setVisible(jugadorActivo[2]);
        lblEstadoAmarillo.setVisible(jugadorActivo[3]);
    }

    private void prepararTurno() {
        if (partidaFinalizada) {
            btnLanzarDado.setEnabled(false);
            return;
        }

        yaLanzoDado = false;

        String nickTurno = nombresPorIndice[turnoActual];
        switch (turnoActual) {
            case 0 -> {
                lblNombreTurno.setText(nickTurno + " (ROJO)");
                lblNombreTurno.setForeground(Color.RED);
            }
            case 1 -> {
                lblNombreTurno.setText(nickTurno + " (VERDE)");
                lblNombreTurno.setForeground(new Color(0, 153, 0));
            }
            case 2 -> {
                lblNombreTurno.setText(nickTurno + " (AZUL)");
                lblNombreTurno.setForeground(Color.BLUE);
            }
            case 3 -> {
                lblNombreTurno.setText(nickTurno + " (AMARILLO)");
                lblNombreTurno.setForeground(new Color(204, 153, 0));
            }
        }

        if (modoEnRed) {
            if (turnoActual == miIndiceJugador) {
                btnLanzarDado.setEnabled(true);
                lblMensaje.setText("¡Es tu turno, " + miNombre + " (" + colorHumano + ")! Lanza el dado.");
            } else {
                btnLanzarDado.setEnabled(false);
                lblMensaje.setText("Esperando jugada de " + nickTurno + " (" + TableroPanel.NOMBRES_JUGADORES[turnoActual] + ")...");
            }
        } else {
            if (turnoActual == indiceHumano) {
                // Turno del jugador humano
                btnLanzarDado.setEnabled(true);
                lblMensaje.setText("¡Es tu turno, " + miNombre + "! Lanza el dado.");
            } else {
                // Turno de bot / rival automático
                btnLanzarDado.setEnabled(false);
                lblMensaje.setText("Turno de " + nickTurno + "...");
                ejecutarTurnoBot();
            }
        }
    }

    private void ejecutarTurnoBot() {
        if (partidaFinalizada) return;

        Thread botThread = new Thread(() -> {
            try {
                if (partidaFinalizada) return;
                Thread.sleep(800);
                if (partidaFinalizada) return;

                SwingUtilities.invokeLater(() -> {
                    if (partidaFinalizada) return;
                    lblMensaje.setText(TableroPanel.NOMBRES_JUGADORES[turnoActual] + " está lanzando el dado...");
                    try {
                        jLabel1.setIcon(new ImageIcon(getClass().getResource("/Elementos/Girando_Dado.png")));
                    } catch (Exception ignored) {}
                });

                Thread.sleep(600);
                if (partidaFinalizada) return;
                valorDado = (int) (Math.random() * 6) + 1;

                SwingUtilities.invokeLater(() -> {
                    if (partidaFinalizada) return;
                    try {
                        String ruta = "/Elementos/Dado_" + valorDado + ".png";
                        jLabel1.setIcon(new ImageIcon(getClass().getResource(ruta)));
                    } catch (Exception ignored) {}
                });

                Thread.sleep(500);
                if (partidaFinalizada) return;

                // Obtener fichas movibles del bot
                List<TableroPanel.Ficha> movibles = tableroPanel.getFichasMovibles(turnoActual, valorDado);
                if (movibles.isEmpty()) {
                    SwingUtilities.invokeLater(() -> {
                        if (!partidaFinalizada) {
                            lblMensaje.setText(TableroPanel.NOMBRES_JUGADORES[turnoActual] + " sacó un " + valorDado + " pero no puede mover.");
                        }
                    });
                    Thread.sleep(1100);
                    if (!partidaFinalizada) {
                        SwingUtilities.invokeLater(this::cambiarTurno);
                    }
                } else {
                    // Elegir la mejor ficha: priorizar sacar de base o la más adelantada
                    TableroPanel.Ficha seleccionada = movibles.get(0);
                    for (TableroPanel.Ficha f : movibles) {
                        if (f.enBase) {
                            seleccionada = f;
                            break;
                        } else if (f.pasosRecorridos > seleccionada.pasosRecorridos) {
                            seleccionada = f;
                        }
                    }

                    TableroPanel.Ficha finalFicha = seleccionada;
                    SwingUtilities.invokeLater(() -> {
                        if (!partidaFinalizada) {
                            lblMensaje.setText(TableroPanel.NOMBRES_JUGADORES[turnoActual] + " mueve su ficha " + (finalFicha.id + 1) + ".");
                            tableroPanel.ejecutarMovimientoConHilo(finalFicha, valorDado);
                        }
                    });
                }

            } catch (InterruptedException ignored) {}
        });

        botThread.setDaemon(true);
        botThread.start();
    }

    private void cambiarTurno() {
        if (partidaFinalizada) return;

        do {
            turnoActual++;
            if (turnoActual > 3) {
                turnoActual = 0;
            }
        } while (!jugadorActivo[turnoActual]);

        prepararTurno();
    }
}
