package com.parchis.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO enviado por red al finalizar una partida para sincronizar los resultados
 * y el scoreboard entre todos los equipos conectados.
 */
public class ResumenPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String partidaId;
    private String ganadorNombre;
    private String ganadorColor;
    private List<ResultadoJugadorDTO> resultados = new ArrayList<>();
    private List<UsuarioDTO> usuariosActualizados = new ArrayList<>();

    public ResumenPartidaDTO() {
    }

    public ResumenPartidaDTO(String partidaId, String ganadorNombre, String ganadorColor,
                             List<ResultadoJugadorDTO> resultados, List<UsuarioDTO> usuariosActualizados) {
        this.partidaId = partidaId;
        this.ganadorNombre = ganadorNombre;
        this.ganadorColor = ganadorColor;
        if (resultados != null) {
            this.resultados = new ArrayList<>(resultados);
        }
        if (usuariosActualizados != null) {
            this.usuariosActualizados = new ArrayList<>(usuariosActualizados);
        }
    }

    public String getPartidaId() {
        return partidaId;
    }

    public void setPartidaId(String partidaId) {
        this.partidaId = partidaId;
    }

    public String getGanadorNombre() {
        return ganadorNombre;
    }

    public void setGanadorNombre(String ganadorNombre) {
        this.ganadorNombre = ganadorNombre;
    }

    public String getGanadorColor() {
        return ganadorColor;
    }

    public void setGanadorColor(String ganadorColor) {
        this.ganadorColor = ganadorColor;
    }

    public List<ResultadoJugadorDTO> getResultados() {
        return resultados;
    }

    public void setResultados(List<ResultadoJugadorDTO> resultados) {
        this.resultados = resultados != null ? resultados : new ArrayList<>();
    }

    public List<UsuarioDTO> getUsuariosActualizados() {
        return usuariosActualizados;
    }

    public void setUsuariosActualizados(List<UsuarioDTO> usuariosActualizados) {
        this.usuariosActualizados = usuariosActualizados != null ? usuariosActualizados : new ArrayList<>();
    }
}
