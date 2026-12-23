package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;
import com.cobo.valde.emi.cajero.catalogo.TipoMovimiento;

import java.math.BigDecimal;

public class CuentaCorriente extends Cuenta {
    private final BigDecimal limiteSobregiro;

    public CuentaCorriente(int numeroCuenta, int pin, BigDecimal saldoInicial, BigDecimal limiteSobregiro) {
        super(numeroCuenta, pin, saldoInicial);
        if (limiteSobregiro == null || limiteSobregiro.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El límite de sobregiro no puede ser negativo.");
        }
        this.limiteSobregiro = limiteSobregiro;
    }

    public BigDecimal getLimiteSobregiro() {
        return limiteSobregiro;
    }

    @Override
    public ResultadoOperacion retirar(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoOperacion.MONTO_INVALIDO;
        }
        BigDecimal disponible = saldo.add(limiteSobregiro);
        if (cantidad.compareTo(disponible) > 0) {
            return ResultadoOperacion.SALDO_INSUFICIENTE;
        }

        saldo = saldo.subtract(cantidad);
        registrarMovimiento(TipoMovimiento.RETIRO, cantidad);
        return ResultadoOperacion.OK;
    }

    @Override
    public String getTipoCuenta() {
        return "Corriente (sobregiro: " + limiteSobregiro + ")";
    }
}
