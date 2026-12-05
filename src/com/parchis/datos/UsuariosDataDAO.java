package com.parchis.datos;

import com.parchis.dtos.UsuarioDTO;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO SQL (SQLite) para la base de datos UsuariosData.
 * Administra autenticación, registro con ID autogenerado, conteo de logins,
 * partidas, victorias, puntos acumulados y sincronización entre equipos en red local.
 */
public class UsuariosDataDAO {

    public static final String DB_ARCHIVO_DEFAULT = "UsuariosData.db";
    private static final String PASSWORD_REMOTO = "__RED_REMOTO__";

    private static UsuariosDataDAO instanciaGlobal;
    private final String jdbcUrl;

    public static synchronized UsuariosDataDAO getInstancia() {
        if (instanciaGlobal == null) {
            instanciaGlobal = new UsuariosDataDAO(DB_ARCHIVO_DEFAULT);
        }
        return instanciaGlobal;
    }

    public UsuariosDataDAO() {
        this(DB_ARCHIVO_DEFAULT);
    }

    public UsuariosDataDAO(String rutaArchivoDb) {
        String ruta = (rutaArchivoDb == null || rutaArchivoDb.isBlank()) ? DB_ARCHIVO_DEFAULT : rutaArchivoDb.trim();
        this.jdbcUrl = ruta.startsWith("jdbc:sqlite:") ? ruta : "jdbc:sqlite:" + ruta;
        inicializarBaseDatos();
    }

    private Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA busy_timeout = 5000");
        }
        return conn;
    }

    /**
     * Crea las tablas si no existen y garantiza que el usuario predeterminado admin/admin exista.
     */
    public final synchronized void inicializarBaseDatos() {
        String sqlUsuarios = """
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL UNIQUE COLLATE NOCASE,
                    contrasena TEXT NOT NULL,
                    numero_login INTEGER NOT NULL DEFAULT 0,
                    numero_partidas INTEGER NOT NULL DEFAULT 0,
                    numero_victorias INTEGER NOT NULL DEFAULT 0,
                    puntos_acumulados INTEGER NOT NULL DEFAULT 0
                )
                """;
        String sqlPartidas = """
                CREATE TABLE IF NOT EXISTS partidas_registradas (
                    partida_id TEXT NOT NULL,
                    nombre_usuario TEXT NOT NULL COLLATE NOCASE,
                    PRIMARY KEY (partida_id, nombre_usuario)
                )
                """;
        String sqlAdmin = """
                INSERT OR IGNORE INTO usuarios
                (nombre, contrasena, numero_login, numero_partidas, numero_victorias, puntos_acumulados)
                VALUES ('admin', 'admin', 0, 0, 0, 0)
                """;

        try (Connection conn = conectar(); Statement st = conn.createStatement()) {
            st.execute(sqlUsuarios);
            st.execute(sqlPartidas);
            st.execute(sqlAdmin);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo inicializar la base de datos UsuariosData: " + ex.getMessage(), ex);
        }
    }

    /**
     * Valida credenciales e incrementa numero_login en +1 cuando el acceso es exitoso.
     *
     * @return UsuarioDTO actualizado o null si las credenciales son incorrectas.
     */
    public synchronized UsuarioDTO autenticar(String nombre, String contrasena) {
        if (nombre == null || nombre.trim().isEmpty() || contrasena == null || contrasena.isEmpty()) {
            return null;
        }
        if (PASSWORD_REMOTO.equals(contrasena)) {
            return null;
        }

        String nombreLimpio = nombre.trim();
        String sqlSelect = """
                SELECT id, nombre, numero_login, numero_partidas, numero_victorias, puntos_acumulados
                FROM usuarios
                WHERE nombre = ? AND contrasena = ?
                """;
        String sqlUpdate = "UPDATE usuarios SET numero_login = numero_login + 1 WHERE id = ?";

        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
                ps.setString(1, nombreLimpio);
                ps.setString(2, contrasena);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                    int id = rs.getInt("id");
                    String nombreDb = rs.getString("nombre");
                    int logins = rs.getInt("numero_login") + 1;
                    int partidas = rs.getInt("numero_partidas");
                    int victorias = rs.getInt("numero_victorias");
                    int puntos = rs.getInt("puntos_acumulados");

                    try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                        psUp.setInt(1, id);
                        psUp.executeUpdate();
                    }
                    conn.commit();
                    return new UsuarioDTO(id, nombreDb, logins, partidas, victorias, puntos);
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al autenticar en UsuariosData: " + ex.getMessage(), ex);
        }
    }

    /**
     * Registra un nuevo usuario validando contraseña y confirmación, con ID autogenerado.
     */
    public synchronized UsuarioDTO registrar(String nombre, String contrasena, String confirmarContrasena) {
        if (nombre == null || nombre.trim().length() < 2) {
            throw new IllegalArgumentException("El usuario (Nombre) debe tener al menos 2 caracteres.");
        }
        String nombreLimpio = nombre.trim();
        if (nombreLimpio.length() > 30) {
            throw new IllegalArgumentException("El usuario (Nombre) no puede exceder 30 caracteres.");
        }
        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        if (PASSWORD_REMOTO.equals(contrasena)) {
            throw new IllegalArgumentException("Contraseña reservada, elige otra.");
        }
        if (!contrasena.equals(confirmarContrasena)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }

        String sqlExiste = "SELECT id, contrasena FROM usuarios WHERE nombre = ?";
        String sqlInsert = """
                INSERT INTO usuarios (nombre, contrasena, numero_login, numero_partidas, numero_victorias, puntos_acumulados)
                VALUES (?, ?, 0, 0, 0, 0)
                """;
        String sqlAdoptarRemoto = "UPDATE usuarios SET contrasena = ? WHERE id = ?";

        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psEx = conn.prepareStatement(sqlExiste)) {
                psEx.setString(1, nombreLimpio);
                try (ResultSet rs = psEx.executeQuery()) {
                    if (rs.next()) {
                        String passActual = rs.getString("contrasena");
                        int existingId = rs.getInt("id");
                        // Si el perfil llegó por sincronización de red y aún no tiene contraseña local, permitir reclamarlo
                        if (PASSWORD_REMOTO.equals(passActual)) {
                            try (PreparedStatement psAdopt = conn.prepareStatement(sqlAdoptarRemoto)) {
                                psAdopt.setString(1, contrasena);
                                psAdopt.setInt(2, existingId);
                                psAdopt.executeUpdate();
                            }
                            conn.commit();
                            return obtenerPorId(existingId);
                        }
                        conn.rollback();
                        throw new IllegalArgumentException("El usuario '" + nombreLimpio + "' ya está registrado.");
                    }
                }
            }

            try (PreparedStatement psIn = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                psIn.setString(1, nombreLimpio);
                psIn.setString(2, contrasena);
                psIn.executeUpdate();

                int nuevoId = -1;
                try (ResultSet keys = psIn.getGeneratedKeys()) {
                    if (keys.next()) {
                        nuevoId = keys.getInt(1);
                    }
                }
                if (nuevoId <= 0) {
                    try (Statement st = conn.createStatement(); ResultSet rsId = st.executeQuery("SELECT last_insert_rowid()")) {
                        if (rsId.next()) {
                            nuevoId = rsId.getInt(1);
                        }
                    }
                }
                conn.commit();
                return new UsuarioDTO(nuevoId, nombreLimpio, 0, 0, 0, 0);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al registrar usuario en UsuariosData: " + ex.getMessage(), ex);
        }
    }

    public synchronized UsuarioDTO obtenerPorId(int id) {
        String sql = "SELECT id, nombre, numero_login, numero_partidas, numero_victorias, puntos_acumulados FROM usuarios WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearUsuario(rs) : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar usuario por ID: " + ex.getMessage(), ex);
        }
    }

    public synchronized UsuarioDTO obtenerPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) return null;
        String sql = "SELECT id, nombre, numero_login, numero_partidas, numero_victorias, puntos_acumulados FROM usuarios WHERE nombre = ?";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearUsuario(rs) : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar usuario por nombre: " + ex.getMessage(), ex);
        }
    }

    /**
     * Lista todos los usuarios registrados ordenados de arriba a abajo por mayor número de victorias.
     */
    public synchronized List<UsuarioDTO> obtenerTodosOrdenadosPorVictorias() {
        String sql = """
                SELECT id, nombre, numero_login, numero_partidas, numero_victorias, puntos_acumulados
                FROM usuarios
                ORDER BY numero_victorias DESC, puntos_acumulados DESC, id ASC
                """;
        return ejecutarConsultaLista(sql);
    }

    /**
     * Lista todos los usuarios registrados ordenados de arriba a abajo por mayor cantidad de puntos acumulados.
     */
    public synchronized List<UsuarioDTO> obtenerTodosOrdenadosPorPuntos() {
        String sql = """
                SELECT id, nombre, numero_login, numero_partidas, numero_victorias, puntos_acumulados
                FROM usuarios
                ORDER BY puntos_acumulados DESC, numero_victorias DESC, id ASC
                """;
        return ejecutarConsultaLista(sql);
    }

    /**
     * Registra de forma idempotente el resultado de una partida para un usuario.
     * Garantiza que aunque lleguen eventos duplicados en red o dos instancias compartan archivo,
     * una misma partida no se sume dos veces al mismo usuario.
     */
    public synchronized void registrarResultadoPartida(String partidaId, String nombreUsuario, boolean gano, int puntosObtenidos) {
        if (partidaId == null || partidaId.isBlank() || nombreUsuario == null || nombreUsuario.isBlank()) {
            return;
        }
        String nombreLimpio = nombreUsuario.trim();
        int puntos = Math.max(0, puntosObtenidos);
        int victoriaDelta = gano ? 1 : 0;

        String sqlMarca = "INSERT OR IGNORE INTO partidas_registradas (partida_id, nombre_usuario) VALUES (?, ?)";
        String sqlEnsureUser = """
                INSERT OR IGNORE INTO usuarios
                (nombre, contrasena, numero_login, numero_partidas, numero_victorias, puntos_acumulados)
                VALUES (?, ?, 0, 0, 0, 0)
                """;
        String sqlUpdate = """
                UPDATE usuarios
                SET numero_partidas = numero_partidas + 1,
                    numero_victorias = numero_victorias + ?,
                    puntos_acumulados = puntos_acumulados + ?
                WHERE nombre = ?
                """;

        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try {
                int inserted;
                try (PreparedStatement psMarca = conn.prepareStatement(sqlMarca)) {
                    psMarca.setString(1, partidaId);
                    psMarca.setString(2, nombreLimpio);
                    inserted = psMarca.executeUpdate();
                }

                if (inserted > 0) {
                    try (PreparedStatement psEnsure = conn.prepareStatement(sqlEnsureUser)) {
                        psEnsure.setString(1, nombreLimpio);
                        psEnsure.setString(2, PASSWORD_REMOTO);
                        psEnsure.executeUpdate();
                    }
                    try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                        psUp.setInt(1, victoriaDelta);
                        psUp.setInt(2, puntos);
                        psUp.setString(3, nombreLimpio);
                        psUp.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al registrar resultado de partida en UsuariosData: " + ex.getMessage(), ex);
        }
    }

    /**
     * Inserta o actualiza las estadísticas acumuladas de un usuario recibido desde otro equipo en red.
     */
    public synchronized void sincronizarUsuarioRemoto(UsuarioDTO remoto) {
        if (remoto == null || remoto.getNombre() == null || remoto.getNombre().isBlank()) {
            return;
        }
        List<UsuarioDTO> unica = new ArrayList<>(1);
        unica.add(remoto);
        sincronizarListaUsuarios(unica);
    }

    /**
     * Sincroniza en una sola transacción una lista completa de usuarios recibidos por red local.
     */
    public synchronized void sincronizarListaUsuarios(List<UsuarioDTO> usuariosRemotos) {
        if (usuariosRemotos == null || usuariosRemotos.isEmpty()) {
            return;
        }
        String sqlExiste = "SELECT id FROM usuarios WHERE nombre = ?";
        String sqlInsert = """
                INSERT INTO usuarios (nombre, contrasena, numero_login, numero_partidas, numero_victorias, puntos_acumulados)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        String sqlUpdate = """
                UPDATE usuarios
                SET numero_login = MAX(numero_login, ?),
                    numero_partidas = MAX(numero_partidas, ?),
                    numero_victorias = MAX(numero_victorias, ?),
                    puntos_acumulados = MAX(puntos_acumulados, ?)
                WHERE nombre = ?
                """;

        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try {
                for (UsuarioDTO u : usuariosRemotos) {
                    if (u == null || u.getNombre() == null || u.getNombre().isBlank()) continue;
                    String nombreLimpio = u.getNombre().trim();
                    boolean existe;
                    try (PreparedStatement psEx = conn.prepareStatement(sqlExiste)) {
                        psEx.setString(1, nombreLimpio);
                        try (ResultSet rs = psEx.executeQuery()) {
                            existe = rs.next();
                        }
                    }

                    if (!existe) {
                        try (PreparedStatement psIn = conn.prepareStatement(sqlInsert)) {
                            psIn.setString(1, nombreLimpio);
                            psIn.setString(2, PASSWORD_REMOTO);
                            psIn.setInt(3, Math.max(0, u.getNumeroLogin()));
                            psIn.setInt(4, Math.max(0, u.getNumeroPartidas()));
                            psIn.setInt(5, Math.max(0, u.getNumeroVictorias()));
                            psIn.setInt(6, Math.max(0, u.getPuntosAcumulados()));
                            psIn.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                            psUp.setInt(1, Math.max(0, u.getNumeroLogin()));
                            psUp.setInt(2, Math.max(0, u.getNumeroPartidas()));
                            psUp.setInt(3, Math.max(0, u.getNumeroVictorias()));
                            psUp.setInt(4, Math.max(0, u.getPuntosAcumulados()));
                            psUp.setString(5, nombreLimpio);
                            psUp.executeUpdate();
                        }
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al sincronizar usuarios remotos: " + ex.getMessage(), ex);
        }
    }

    private List<UsuarioDTO> ejecutarConsultaLista(String sql) {
        List<UsuarioDTO> lista = new ArrayList<>();
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al consultar UsuariosData: " + ex.getMessage(), ex);
        }
        return lista;
    }

    private UsuarioDTO mapearUsuario(ResultSet rs) throws SQLException {
        return new UsuarioDTO(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getInt("numero_login"),
                rs.getInt("numero_partidas"),
                rs.getInt("numero_victorias"),
                rs.getInt("puntos_acumulados")
        );
    }
}
