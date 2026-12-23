package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;
import com.cobo.valde.emi.cajero.catalogo.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Cuenta {
    private final int numeroCuenta;
    private final int pin;
    protected BigDecimal saldo;
    private final List<Movimiento> movimientos;

    protected Cuenta(int numeroCuenta, int pin, BigDecimal saldoInicial) {
        this.numeroCuenta = numeroCuenta;
        this.pin = pin;
        this.saldo = saldoInicial;
        this.movimientos = new ArrayList<>();
    }

    public int getNumeroCuenta() {
        return numeroCuenta;
    }

    public boolean validarPin(int pin) {
        return this.pin == pin;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public List<Movimiento> getMovimientos() {
        return Collections.unmodifiableList(movimientos);
    }

    public ResultadoOperacion depositar(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacion.MONTO_INVALIDO;
        }

        saldo = saldo.add(cantidad);
        registrarMovimiento(TipoMovimiento.DEPOSITO, cantidad);
        return ResultadoOperacion.OK;
    }

    public abstract ResultadoOperacion retirar(BigDecimal cantidad);

    public abstract String getTipoCuenta();

    protected void registrarMovimiento(TipoMovimiento tipo, BigDecimal monto) {
        movimientos.add(new Movimiento(LocalDateTime.now(), tipo, monto));
    }

    public void cargarMovimiento(Movimiento movimiento) {
        movimientos.add(movimiento);
    }
}
