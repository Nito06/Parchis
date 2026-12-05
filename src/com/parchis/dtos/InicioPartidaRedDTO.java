package com.parchis.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO enviado al iniciar partida en red para sincronizar tanto los colores
 * como los jugadores (nicknames e IDs de usuario) y el identificador único de partida.
 */
public class InicioPartidaRedDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String partidaId;
    private List<String> coloresActivos = new ArrayList<>();
    private List<JugadorDTO> jugadores = new ArrayList<>();
    private List<UsuarioDTO> usuariosRegistrados = new ArrayList<>();

    public InicioPartidaRedDTO() {
    }

    public InicioPartidaRedDTO(String partidaId, List<String> coloresActivos,
                               List<JugadorDTO> jugadores, List<UsuarioDTO> usuariosRegistrados) {
        this.partidaId = partidaId;
        if (coloresActivos != null) {
            this.coloresActivos = new ArrayList<>(coloresActivos);
        }
        if (jugadores != null) {
            this.jugadores = new ArrayList<>(jugadores);
        }
        if (usuariosRegistrados != null) {
            this.usuariosActualizadosSet(usuariosRegistrados);
        }
    }

    private void usuariosActualizadosSet(List<UsuarioDTO> lista) {
        this.usuariosRegistrados = new ArrayList<>(lista);
    }

    public String getPartidaId() {
        return partidaId;
    }

    public void setPartidaId(String partidaId) {
        this.partidaId = partidaId;
    }

    public List<String> getColoresActivos() {
        return coloresActivos;
    }

    public void setColoresActivos(List<String> coloresActivos) {
        this.coloresActivos = coloresActivos != null ? coloresActivos : new ArrayList<>();
    }

    public List<JugadorDTO> getJugadores() {
        return jugadores;
    }

    public void setJugadores(List<JugadorDTO> jugadores) {
        this.jugadores = jugadores != null ? jugadores : new ArrayList<>();
    }

    public List<UsuarioDTO> getUsuariosRegistrados() {
        return usuariosRegistrados;
    }

    public void setUsuariosRegistrados(List<UsuarioDTO> usuariosRegistrados) {
        this.usuariosRegistrados = usuariosRegistrados != null ? usuariosRegistrados : new ArrayList<>();
    }
}
