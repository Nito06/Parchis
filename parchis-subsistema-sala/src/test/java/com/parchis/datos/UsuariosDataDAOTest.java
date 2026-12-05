package com.parchis.datos;

import com.parchis.dtos.UsuarioDTO;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class UsuariosDataDAOTest {

    @TempDir
    Path tempDir;

    @Test
    public void testAdminPrecreadoYConteoLogin() {
        UsuariosDataDAO dao = new UsuariosDataDAO(tempDir.resolve("UsuariosData.db").toString());

        assertNull(dao.autenticar("admin", "incorrecta"), "Contraseña incorrecta debe fallar");

        UsuarioDTO u1 = dao.autenticar("admin", "admin");
        assertNotNull(u1, "admin/admin debe existir previamente en UsuariosData");
        assertEquals("admin", u1.getNombre());
        assertEquals(1, u1.getNumeroLogin());

        UsuarioDTO u2 = dao.autenticar("admin", "admin");
        assertNotNull(u2);
        assertEquals(2, u2.getNumeroLogin());
    }

    @Test
    public void testRegistroValidacionesYIdAutogenerado() {
        UsuariosDataDAO dao = new UsuariosDataDAO(tempDir.resolve("UsuariosData.db").toString());

        assertThrows(IllegalArgumentException.class, () ->
                dao.registrar("Carlos", "1234", "4321"), "Contraseñas distintas deben fallar");

        UsuarioDTO carlos = dao.registrar("Carlos", "clave1", "clave1");
        assertTrue(carlos.getId() > 1, "Debe generar un ID autoincremental");
        assertEquals("Carlos", carlos.getNombre());
        assertEquals(0, carlos.getNumeroLogin());

        assertThrows(IllegalArgumentException.class, () ->
                dao.registrar("carlos", "otra", "otra"), "Usuario duplicado debe fallar");

        UsuarioDTO loginCarlos = dao.autenticar("Carlos", "clave1");
        assertNotNull(loginCarlos);
        assertEquals(carlos.getId(), loginCarlos.getId());
        assertEquals(1, loginCarlos.getNumeroLogin());
    }

    @Test
    public void testResultadosPartidaIdempotentesYOrdenamientoScoreboard() {
        UsuariosDataDAO dao = new UsuariosDataDAO(tempDir.resolve("UsuariosData.db").toString());
        dao.registrar("Ana", "123", "123");
        dao.registrar("Luis", "123", "123");

        // Partida 1: Ana gana con 200 pts, Luis pierde con 350 pts
        dao.registrarResultadoPartida("P-1", "Ana", true, 200);
        dao.registrarResultadoPartida("P-1", "Luis", false, 350);
        // Llamada repetida de red con el mismo ID no debe duplicar
        dao.registrarResultadoPartida("P-1", "Ana", true, 200);

        // Partida 2: Ana vuelve a ganar con 100 pts (total 2 victorias, 300 pts)
        dao.registrarResultadoPartida("P-2", "Ana", true, 100);
        dao.registrarResultadoPartida("P-2", "Luis", false, 150); // Luis total 0 victorias, 500 pts

        List<UsuarioDTO> porVictorias = dao.obtenerTodosOrdenadosPorVictorias();
        assertEquals(3, porVictorias.size()); // admin, Ana, Luis
        assertEquals("Ana", porVictorias.get(0).getNombre());
        assertEquals(2, porVictorias.get(0).getNumeroVictorias());
        assertEquals(2, porVictorias.get(0).getNumeroPartidas());
        assertEquals(300, porVictorias.get(0).getPuntosAcumulados());

        List<UsuarioDTO> porPuntos = dao.obtenerTodosOrdenadosPorPuntos();
        assertEquals("Luis", porPuntos.get(0).getNombre());
        assertEquals(500, porPuntos.get(0).getPuntosAcumulados());
        assertEquals("Ana", porPuntos.get(1).getNombre());
    }

    @Test
    public void testSincronizacionRemotaEnRed() {
        UsuariosDataDAO dao = new UsuariosDataDAO(tempDir.resolve("UsuariosData.db").toString());
        dao.autenticar("admin", "admin");

        UsuarioDTO remotoNuevo = new UsuarioDTO(99, "MariaRemota", 3, 4, 2, 740);
        UsuarioDTO remotoAdmin = new UsuarioDTO(1, "admin", 5, 2, 1, 310);

        dao.sincronizarListaUsuarios(Arrays.asList(remotoNuevo, remotoAdmin));

        UsuarioDTO mariaLocal = dao.obtenerPorNombre("MariaRemota");
        assertNotNull(mariaLocal);
        assertEquals(3, mariaLocal.getNumeroLogin());
        assertEquals(4, mariaLocal.getNumeroPartidas());
        assertEquals(2, mariaLocal.getNumeroVictorias());
        assertEquals(740, mariaLocal.getPuntosAcumulados());

        UsuarioDTO adminLocal = dao.obtenerPorNombre("admin");
        assertEquals(5, adminLocal.getNumeroLogin());
        assertEquals(2, adminLocal.getNumeroPartidas());
        assertEquals(1, adminLocal.getNumeroVictorias());
        assertEquals(310, adminLocal.getPuntosAcumulados());
    }
}
