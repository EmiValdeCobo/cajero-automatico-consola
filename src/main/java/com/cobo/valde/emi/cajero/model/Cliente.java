package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    public int getPin() {
        return pin;
    }

    public List<Cuenta> getCuentas() {
        return List.copyOf(cuentas);
    }

    public void cargarCuenta(Cuenta cuenta) {
        cuentas.add(cuenta);
    }

    public List<String> getResumenCuentas() {
        return cuentas.stream()
                .map(c -> c.getNumeroCuenta() + " [" + c.getTipoCuenta() + "]")
                .toList();
    }

    public void abrirCuentaAhorro(int numero, BigDecimal saldoInicial) {
        validarNuevaCuenta(numero, saldoInicial);
        cuentas.add(new CuentaAhorro(numero, pin, saldoInicial));
    }

    public void abrirCuentaCorriente(int numero, BigDecimal saldoInicial, BigDecimal limiteSobregiro) {
        validarNuevaCuenta(numero, saldoInicial);
        cuentas.add(new CuentaCorriente(numero, pin, saldoInicial, limiteSobregiro));
    }

    private void validarNuevaCuenta(int numero, BigDecimal saldoInicial) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de cuenta debe ser positivo.");
        }
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo inicial debe ser válido y no negativo.");
        }
        if (tieneCuenta(numero)) {
            throw new IllegalArgumentException("El cliente ya tiene una cuenta con ese número.");
        }
    }

    public boolean tieneCuenta(int numeroCuenta) {
        return buscarCuenta(numeroCuenta) != null;
    }

    public boolean validarCuenta(int numeroCuenta, int pin) {
        return cuentas.stream()
                .anyMatch(cuenta -> cuenta.getNumeroCuenta() == numeroCuenta
                        && cuenta.validarPin(pin));
    }

    public ResultadoOperacion depositar(int numeroCuenta, BigDecimal cantidad) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null
                ? ResultadoOperacion.CUENTA_NO_ENCONTRADA
                : cuenta.depositar(cantidad);
    }

    public ResultadoOperacion retirar(int numeroCuenta, BigDecimal cantidad) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null
                ? ResultadoOperacion.CUENTA_NO_ENCONTRADA
                : cuenta.retirar(cantidad);
    }

    public Optional<BigDecimal> consultarSaldo(int numeroCuenta) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null ? Optional.empty() : Optional.of(cuenta.getSaldo());
    }

    public Optional<List<Movimiento>> consultarMovimientos(int numeroCuenta) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        return cuenta == null ? Optional.empty() : Optional.of(cuenta.getMovimientos());
    }

    private Cuenta buscarCuenta(int numeroCuenta) {
        return cuentas.stream()
                .filter(cuenta -> cuenta.getNumeroCuenta() == numeroCuenta)
                .findFirst()
                .orElse(null);
    }
}
