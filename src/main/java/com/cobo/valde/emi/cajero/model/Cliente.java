package com.cobo.valde.emi.cajero.model;

public class Cliente {
    private String nombre;
    private String identificacion;
    private int cuenta;
    private Cuenta cuentaCliente;

    public Cliente(String nombre, String identificacion, int cuenta, int pin) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.cuenta = cuenta;
        this.cuentaCliente = new Cuenta(pin, 0);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public int getCuenta() {
        return cuenta;
    }

    public void setCuenta(int cuenta) {
        this.cuenta = cuenta;
    }

    public boolean validarCuenta(int cuenta, int pin) {
        return this.cuenta == cuenta && this.cuentaCliente.getPin() == pin;
    }

    public void imprimir(){
        System.out.println("\n==================================================");
        System.out.println("Nombre: " + nombre);
        System.out.println("Identificación: " + identificacion);
        System.out.println("Cuenta: " + cuenta);
        System.out.println("==================================================\n");
    }
}
