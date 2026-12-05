package parchis.presentacion;

import com.parchis.datos.UsuariosDataDAO;
import com.parchis.dtos.UsuarioDTO;

/**
 * Mantiene la sesión activa del usuario autenticado en la aplicación.
 */
public final class SesionUsuario {

    private static UsuarioDTO usuarioActual;

    private SesionUsuario() {
    }

    public static synchronized void setUsuarioActual(UsuarioDTO usuario) {
        usuarioActual = usuario;
    }

    public static synchronized UsuarioDTO getUsuarioActual() {
        return usuarioActual;
    }

    public static synchronized int getIdUsuario() {
        return usuarioActual != null ? usuarioActual.getId() : 0;
    }

    public static synchronized String getNombreUsuario() {
        return (usuarioActual != null && usuarioActual.getNombre() != null && !usuarioActual.getNombre().isBlank())
                ? usuarioActual.getNombre()
                : "Jugador";
    }

    public static synchronized UsuarioDTO refrescarDesdeBD() {
        if (usuarioActual != null && usuarioActual.getNombre() != null) {
            UsuarioDTO actualizado = UsuariosDataDAO.getInstancia().obtenerPorNombre(usuarioActual.getNombre());
            if (actualizado != null) {
                usuarioActual = actualizado;
            }
        }
        return usuarioActual;
    }

    public static synchronized void cerrarSesion() {
        usuarioActual = null;
    }
}
