package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;

public class Cuenta {
    private final int numeroCuenta;
    private final int pin;
    private double saldo;

    public Cuenta(int numeroCuenta, int pin, double saldo) {
        this.numeroCuenta = numeroCuenta;
        this.pin = pin;
        this.saldo = saldo;
    }

    public int getNumeroCuenta() {
        return numeroCuenta;
    }

    public boolean validarPin(int pin) {
        return this.pin == pin;
    }

    public double getSaldo() {
        return saldo;
    }

    public ResultadoOperacion depositar(double cantidad) {
        if (!Double.isFinite(cantidad) || cantidad <= 0
                || !Double.isFinite(saldo + cantidad)) {
            return ResultadoOperacion.MONTO_INVALIDO;
        }

        saldo += cantidad;
        return ResultadoOperacion.OK;
    }

    public ResultadoOperacion retirar(double cantidad) {
        if (!Double.isFinite(cantidad) || cantidad <= 0) {
            return ResultadoOperacion.MONTO_INVALIDO;
        }
        if (cantidad > saldo) {
            return ResultadoOperacion.SALDO_INSUFICIENTE;
        }

        saldo -= cantidad;
        return ResultadoOperacion.OK;
    }
}
