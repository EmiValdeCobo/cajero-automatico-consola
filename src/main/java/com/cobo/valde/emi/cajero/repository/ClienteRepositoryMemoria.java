package com.cobo.valde.emi.cajero.repository;

import com.cobo.valde.emi.cajero.model.Cliente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ClienteRepositoryMemoria implements ClienteRepository {
    private final List<Cliente> clientes;

    public ClienteRepositoryMemoria() {
        this.clientes = new ArrayList<>();
    }

    @Override
    public void guardar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        clientes.add(cliente);
    }

    @Override
    public Optional<Cliente> buscarPorCuentaYPin(int numeroCuenta, int pin) {
        return clientes.stream()
                .filter(cliente -> cliente.validarCuenta(numeroCuenta, pin))
                .findFirst();
    }

    @Override
    public List<Cliente> listarTodos() {
        return Collections.unmodifiableList(clientes);
    }
}
