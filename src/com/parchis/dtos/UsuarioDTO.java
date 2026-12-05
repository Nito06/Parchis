package com.parchis.dtos;

import java.io.Serializable;

/**
 * DTO que representa un usuario registrado en la base de datos SQL UsuariosData.
 * Se utiliza tanto en el login local como para sincronizar estadísticas y scoreboard en red.
 */
public class UsuarioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private int numeroLogin;
    private int numeroPartidas;
    private int numeroVictorias;
    private int puntosAcumulados;

    public UsuarioDTO() {
    }

    public UsuarioDTO(int id, String nombre, int numeroLogin, int numeroPartidas, int numeroVictorias, int puntosAcumulados) {
        this.id = id;
        this.nombre = nombre;
        this.numeroLogin = numeroLogin;
        this.numeroPartidas = numeroPartidas;
        this.numeroVictorias = numeroVictorias;
        this.puntosAcumulados = puntosAcumulados;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getNumeroLogin() {
        return numeroLogin;
    }

    public void setNumeroLogin(int numeroLogin) {
        this.numeroLogin = numeroLogin;
    }

    public int getNumeroPartidas() {
        return numeroPartidas;
    }

    public void setNumeroPartidas(int numeroPartidas) {
        this.numeroPartidas = numeroPartidas;
    }

    public int getNumeroVictorias() {
        return numeroVictorias;
    }

    public void setNumeroVictorias(int numeroVictorias) {
        this.numeroVictorias = numeroVictorias;
    }

    public int getPuntosAcumulados() {
        return puntosAcumulados;
    }

    public void setPuntosAcumulados(int puntosAcumulados) {
        this.puntosAcumulados = puntosAcumulados;
    }

    @Override
    public String toString() {
        return "UsuarioDTO{id=" + id + ", nombre='" + nombre + "', logins=" + numeroLogin
                + ", partidas=" + numeroPartidas + ", victorias=" + numeroVictorias
                + ", puntos=" + puntosAcumulados + '}';
    }
}
