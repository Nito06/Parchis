package parchis.presentacion;

import java.awt.Image;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.ImageIcon;

/**
 * Cargador y caché de íconos PNG almacenados en /Elementos/ para las vistas Swing.
 */
public final class IconosElementos {

    private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();

    private IconosElementos() {
    }

    public static ImageIcon cargar(String nombreArchivo, int tamano) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return null;
        }
        String clave = nombreArchivo + "@" + tamano;
        return CACHE.computeIfAbsent(clave, k -> {
            URL url = IconosElementos.class.getResource("/Elementos/" + nombreArchivo);
            if (url == null) {
                return null;
            }
            ImageIcon base = new ImageIcon(url);
            if (tamano > 0 && (base.getIconWidth() != tamano || base.getIconHeight() != tamano)) {
                Image escalada = base.getImage().getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH);
                return new ImageIcon(escalada);
            }
            return base;
        });
    }

    public static String imgHtml(String nombreArchivo, int tamano) {
        URL url = IconosElementos.class.getResource("/Elementos/" + nombreArchivo);
        if (url == null) {
            return "";
        }
        return "<img src='" + url.toExternalForm() + "' width='" + tamano + "' height='" + tamano + "'> ";
    }
}
