package parchis;

import com.parchis.datos.UsuariosDataDAO;
import com.parchis.dtos.UsuarioDTO;
import javax.swing.SwingUtilities;

public class Parchis {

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
