package parchis.presentacion;

import com.parchis.datos.UsuariosDataDAO;
import com.parchis.dtos.UsuarioDTO;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada principal de la aplicación Parchís en Maven.
 * Solicita el login en UsuariosData antes de mostrar la pantalla principal.
 */
public class ParchisMain {

    public static void main(String[] args) {
        UsuariosDataDAO.getInstancia();
        SwingUtilities.invokeLater(() -> {
            UsuarioDTO usuario = DialogoLogin.solicitarLogin(null);
            if (usuario == null) {
                System.exit(0);
                return;
            }
            new ParchisFames(usuario).setVisible(true);
        });
    }
}
