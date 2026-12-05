package com.parchis.dtos;

import java.io.Serializable;

/**
 * DTO que representa el desempeño de un jugador al finalizar una partida.
 */
public class ResultadoJugadorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idUsuario;
    private String nombre;
    private String color;
    private int puntosObtenidos;
    private boolean gano;
    private int fichasCoronadas;
    private int capturas;

    public ResultadoJugadorDTO() {
    }

    public ResultadoJugadorDTO(int idUsuario, String nombre, String color, int puntosObtenidos, boolean gano, int fichasCoronadas, int capturas) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.color = color;
        this.puntosObtenidos = puntosObtenidos;
        this.gano = gano;
        this.fichasCoronadas = fichasCoronadas;
        this.capturas = capturas;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public void setPuntosObtenidos(int puntosObtenidos) {
        this.puntosObtenidos = puntosObtenidos;
    }

    public boolean isGano() {
        return gano;
    }

    public void setGano(boolean gano) {
        this.gano = gano;
    }

    public int getFichasCoronadas() {
        return fichasCoronadas;
    }

    public void setFichasCoronadas(int fichasCoronadas) {
        this.fichasCoronadas = fichasCoronadas;
    }

    public int getCapturas() {
        return capturas;
    }

    public void setCapturas(int capturas) {
        this.capturas = capturas;
    }
}
