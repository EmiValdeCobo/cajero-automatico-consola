package com.cobo.valde.emi.cajero.model;

public class Cuenta {
    private int pin;
    private double saldo;

    public Cuenta(int pin, double saldo) {
        this.pin = pin;
        this.saldo = saldo;
    }

    public int getPin() {
        return pin;
    }

    public void setPin(int pin) {
        this.pin = pin;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public double depositar(int cantidad) {
        this.saldo += cantidad;
        return this.saldo;
    }

    public double retirar(int cantidad) {
        if (cantidad <= this.saldo && cantidad > 0 ) {
            this.saldo -= cantidad;
            return this.saldo;
        } else {
            System.out.println("Saldo insuficiente");
            return this.saldo;
        }
    }
}
