package com.platinum.modelo;

public class Ejecutivo {

    private String rutEjecutivo;
    private String nombre;
    private String departamento;
    private int idUsuario;

    public Ejecutivo() {
    }

    public Ejecutivo(String rutEjecutivo,
                     String nombre,
                     String departamento,
                     int idUsuario) {

        this.rutEjecutivo = rutEjecutivo;
        this.nombre = nombre;
        this.departamento = departamento;
        this.idUsuario = idUsuario;
    }

    public String getRutEjecutivo() {
        return rutEjecutivo;
    }

    public void setRutEjecutivo(String rutEjecutivo) {
        this.rutEjecutivo = rutEjecutivo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
}