package com.cobo.valde.emi.cajero.model;

public class Cuenta {
    private int pin;
    private double saldo;

    public Cuenta(int pin, double saldo) {
        this.pin = pin;
        this.saldo = saldo;
    }

    public boolean validarPin(int pin) {
        return this.pin == pin;
    }

    public double getSaldo() {
        return saldo;
    }

    public boolean depositar(double cantidad) {
        if (!Double.isFinite(cantidad) || cantidad <= 0
                || !Double.isFinite(saldo + cantidad)) {
            return false;
        }

        saldo += cantidad;
        return true;
    }

    public boolean retirar(double cantidad) {
        if (!Double.isFinite(cantidad) || cantidad <= 0 || cantidad > saldo) {
            return false;
        }

        saldo -= cantidad;
        return true;
    }
}
