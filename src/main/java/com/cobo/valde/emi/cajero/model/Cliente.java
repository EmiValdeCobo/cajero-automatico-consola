package com.cobo.valde.emi.cajero.model;

public class Cliente {
    private String nombre;
    private String identificacion;
    private int numeroCuenta;
    private Cuenta cuentaCliente;

    public Cliente(String nombre, String identificacion, int cuenta, int pin) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.numeroCuenta = cuenta;
        this.cuentaCliente = new Cuenta(pin, 0);
    }

    public String getNombre() {
        return nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public int getNumeroCuenta() {
        return numeroCuenta;
    }

    public Cuenta getCuentaCliente() {
        return cuentaCliente;
    }

    public boolean validarCuenta(int cuenta, int pin) {
        return this.numeroCuenta == cuenta && this.cuentaCliente.validarPin(pin);
    }
}
