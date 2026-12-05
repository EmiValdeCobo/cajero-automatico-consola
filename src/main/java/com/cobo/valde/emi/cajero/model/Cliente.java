package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

public class Cliente {
    private final String nombre;
    private final String identificacion;
    private final int pin;
    private final List<Cuenta> cuentas;

    public Cliente(String nombre, String identificacion, int pin) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.pin = pin;
        this.cuentas = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public List<Integer> getNumerosCuentas() {
        return cuentas.stream()
                .map(Cuenta::getNumeroCuenta)
                .toList();
    }

    public void abrirCuenta(int numero, double saldoInicial) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de cuenta debe ser positivo.");
        }
        if (!Double.isFinite(saldoInicial) || saldoInicial < 0) {
            throw new IllegalArgumentException("El saldo inicial debe ser válido y no negativo.");
        }
        if (tieneCuenta(numero)) {
            throw new IllegalArgumentException("El cliente ya tiene una cuenta con ese número.");
        }

        cuentas.add(new Cuenta(numero, pin, saldoInicial));
    }

    public boolean tieneCuenta(int numeroCuenta) {
        return buscarCuenta(numeroCuenta) != null;
    }

    public boolean validarCuenta(int numeroCuenta, int pin) {
        return cuentas.stream()
                .anyMatch(cuenta -> cuenta.getNumeroCuenta() == numeroCuenta
                        && cuenta.validarPin(pin));
    }

    public ResultadoOperacion depositar(int numeroCuenta, double cantidad) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null
                ? ResultadoOperacion.CUENTA_NO_ENCONTRADA
                : cuenta.depositar(cantidad);
    }

    public ResultadoOperacion retirar(int numeroCuenta, double cantidad) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null
                ? ResultadoOperacion.CUENTA_NO_ENCONTRADA
                : cuenta.retirar(cantidad);
    }

    public OptionalDouble consultarSaldo(int numeroCuenta) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null ? OptionalDouble.empty() : OptionalDouble.of(cuenta.getSaldo());
    }

    private Cuenta buscarCuenta(int numeroCuenta) {
        return cuentas.stream()
                .filter(cuenta -> cuenta.getNumeroCuenta() == numeroCuenta)
                .findFirst()
                .orElse(null);
    }
}
