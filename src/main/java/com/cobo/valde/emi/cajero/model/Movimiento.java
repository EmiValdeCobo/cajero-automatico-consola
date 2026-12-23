package com.cobo.valde.emi.cajero.model;

import com.cobo.valde.emi.cajero.catalogo.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Movimiento(LocalDateTime fecha, TipoMovimiento tipo, BigDecimal monto) {
    public Movimiento {
        Objects.requireNonNull(fecha, "La fecha no puede ser nula.");
        Objects.requireNonNull(tipo, "El tipo de movimiento no puede ser nulo.");
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del movimiento debe ser mayor que cero.");
        }
    }
}
