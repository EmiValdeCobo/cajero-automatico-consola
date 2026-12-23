package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;
import com.cobo.valde.emi.cajero.catalogo.TipoMovimiento;

import java.math.BigDecimal;

public class CuentaAhorro extends Cuenta {

    public CuentaAhorro(int numeroCuenta, int pin, BigDecimal saldoInicial) {
        super(numeroCuenta, pin, saldoInicial);
    }

    @Override
    public ResultadoOperacion retirar(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacion.MONTO_INVALIDO;
        }
        if (cantidad.compareTo(saldo) > 0) {
            return ResultadoOperacion.SALDO_INSUFICIENTE;
        }

        saldo = saldo.subtract(cantidad);
        registrarMovimiento(TipoMovimiento.RETIRO, cantidad);
        return ResultadoOperacion.OK;
    }

    @Override
    public String getTipoCuenta() {
        return "Ahorro";
    }
}
