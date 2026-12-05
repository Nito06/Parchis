package com.parchis.eventos;

import com.parchis.dtos.EventoDTO;
import com.parchis.dtos.MovimientoDTO;
import com.parchis.dtos.ResultadoJugadorDTO;
import com.parchis.dtos.ResumenPartidaDTO;
import com.parchis.dtos.TipoEvento;
import com.parchis.dtos.UsuarioDTO;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EventosJuegoTest {

    private static EventBroker broker;
    private static final int PUERTO_TEST = 9998;

    @BeforeAll
    public static void iniciar() {
        broker = new EventBroker(PUERTO_TEST);
        broker.iniciar();
    }

    @AfterAll
    public static void detener() {
        if (broker != null) {
            broker.detener();
        }
    }

    @Test
    public void testSincronizacionMovimientoYDado() throws InterruptedException {
        EventClient host = new EventClient("localhost", PUERTO_TEST);
        EventClient cliente = new EventClient("localhost", PUERTO_TEST);

        assertTrue(host.conectar(), "Host debe conectar");
        assertTrue(cliente.conectar(), "Cliente debe conectar");

        CountDownLatch latchDado = new CountDownLatch(1);
        CountDownLatch latchMov = new CountDownLatch(1);
        AtomicInteger dadoRecibido = new AtomicInteger(0);
        AtomicBoolean movRecibido = new AtomicBoolean(false);

        cliente.suscribir(evento -> {
            if (evento.getTipo() == TipoEvento.DADO_LANZADO) {
                dadoRecibido.set((int) evento.getPayload());
                latchDado.countDown();
            } else if (evento.getTipo() == TipoEvento.FICHA_MOVIDA) {
                MovimientoDTO mov = (MovimientoDTO) evento.getPayload();
                if (mov.getJugador() == 0 && mov.getIdFicha() == 1 && mov.getPasos() == 6) {
                    movRecibido.set(true);
                    latchMov.countDown();
                }
            }
        });

        // 1. Host publica dado lanzado = 6
        host.publicarEvento(new EventoDTO(TipoEvento.DADO_LANZADO, "Host", "SALA-01", 6));
        assertTrue(latchDado.await(3, TimeUnit.SECONDS), "El cliente debe recibir el dado");
        assertEquals(6, dadoRecibido.get());

        // 2. Host publica movimiento de ficha (jugador=0, ficha=1, pasos=6)
        host.publicarEvento(new EventoDTO(TipoEvento.FICHA_MOVIDA, "Host", "SALA-01", new MovimientoDTO(0, 1, 6)));
        assertTrue(latchMov.await(3, TimeUnit.SECONDS), "El cliente debe recibir el movimiento de ficha");
        assertTrue(movRecibido.get());

        host.desconectar();
        cliente.desconectar();
    }

    @Test
    public void testSincronizacionScoreboardYResultadosEnRed() throws InterruptedException {
        EventClient pcHost = new EventClient("localhost", PUERTO_TEST);
        EventClient pcCliente = new EventClient("localhost", PUERTO_TEST);

        assertTrue(pcHost.conectar(), "PC Host debe conectar");
        assertTrue(pcCliente.conectar(), "PC Cliente debe conectar");

        CountDownLatch latchSync = new CountDownLatch(1);
        CountDownLatch latchResultado = new CountDownLatch(1);
        AtomicReference<ResumenPartidaDTO> resumenRecibido = new AtomicReference<>();

        pcHost.suscribir(evento -> {
            if (evento.getTipo() == TipoEvento.USUARIOS_SINCRONIZADOS && "PC-B".equals(evento.getEmisorId())) {
                latchSync.countDown();
            }
        });

        pcCliente.suscribir(evento -> {
            if (evento.getTipo() == TipoEvento.RESULTADO_PARTIDA && "PC-A".equals(evento.getEmisorId())) {
                if (evento.getPayload() instanceof ResumenPartidaDTO res) {
                    resumenRecibido.set(res);
                    latchResultado.countDown();
                }
            }
        });

        EventoDTO evSync = new EventoDTO(
                TipoEvento.USUARIOS_SINCRONIZADOS,
                "Maria",
                "SALA-01",
                Arrays.asList(new UsuarioDTO(2, "Maria", 1, 0, 0, 0))
        );
        evSync.setEmisorId("PC-B");
        pcCliente.publicarEvento(evSync);
        assertTrue(latchSync.await(3, TimeUnit.SECONDS), "Host debe recibir usuarios sincronizados de PC-B");

        ResumenPartidaDTO resumen = new ResumenPartidaDTO(
                "PARTIDA-999",
                "admin",
                "Rojo",
                Arrays.asList(
                        new ResultadoJugadorDTO(1, "admin", "Rojo", 420, true, 4, 2),
                        new ResultadoJugadorDTO(2, "Maria", "Verde", 185, false, 1, 0)
                ),
                Arrays.asList(
                        new UsuarioDTO(1, "admin", 1, 1, 1, 420),
                        new UsuarioDTO(2, "Maria", 1, 1, 0, 185)
                )
        );
        EventoDTO evRes = new EventoDTO(TipoEvento.RESULTADO_PARTIDA, "admin", "SALA-01", resumen);
        evRes.setEmisorId("PC-A");
        pcHost.publicarEvento(evRes);

        assertTrue(latchResultado.await(3, TimeUnit.SECONDS), "Cliente debe recibir el resumen de partida");
        assertNotNull(resumenRecibido.get());
        assertEquals("PARTIDA-999", resumenRecibido.get().getPartidaId());
        assertEquals(2, resumenRecibido.get().getUsuariosActualizados().size());

        pcHost.desconectar();
        pcCliente.desconectar();
    }
}
