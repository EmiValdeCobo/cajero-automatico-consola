package com.cobo.valde.emi.cajero.repository;

import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.model.Movimiento;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository {
    void guardar(Cliente cliente);

    Optional<Cliente> buscarPorCuentaYPin(int numeroCuenta, int pin);

    List<Cliente> listarTodos();

    default void registrarMovimiento(int numeroCuenta, BigDecimal nuevoSaldo, Movimiento movimiento) {
        // Las implementaciones en memoria no necesitan persistencia adicional.
    }
}
