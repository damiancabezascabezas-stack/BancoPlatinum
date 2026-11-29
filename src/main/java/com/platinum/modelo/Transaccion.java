package com.platinum.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaccion {

    private int id;
    private String rutCliente;
    private String rutDueno;
    private int idCuenta;
    private BigDecimal montoTransferencia;
    private String cuentaTransferencia;
    private String tipoCuenta;
    private String bancoDestino;
    private LocalDateTime fecha;

    public Transaccion() {
    }

    public Transaccion(int id,
                       String rutCliente,
                       String rutDueno,
                       int idCuenta,
                       BigDecimal montoTransferencia,
                       String cuentaTransferencia,
                       String tipoCuenta,
                       String bancoDestino,
                       LocalDateTime fecha) {

        this.id = id;
        this.rutCliente = rutCliente;
        this.rutDueno = rutDueno;
        this.idCuenta = idCuenta;
        this.montoTransferencia = montoTransferencia;
        this.cuentaTransferencia = cuentaTransferencia;
        this.tipoCuenta = tipoCuenta;
        this.bancoDestino = bancoDestino;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) {
        this.rutCliente = rutCliente;
    }

    public String getRutDueno() {
        return rutDueno;
    }

    public void setRutDueno(String rutDueno) {
        this.rutDueno = rutDueno;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public BigDecimal getMontoTransferencia() {
        return montoTransferencia;
    }

    public void setMontoTransferencia(
            BigDecimal montoTransferencia) {

        this.montoTransferencia = montoTransferencia;
    }

    public String getCuentaTransferencia() {
        return cuentaTransferencia;
    }

    public void setCuentaTransferencia(
            String cuentaTransferencia) {

        this.cuentaTransferencia = cuentaTransferencia;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public String getBancoDestino() {
        return bancoDestino;
    }

    public void setBancoDestino(String bancoDestino) {
        this.bancoDestino = bancoDestino;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}