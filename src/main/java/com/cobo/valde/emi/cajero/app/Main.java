package com.cobo.valde.emi.cajero.app;

import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.repository.ClienteRepository;
import com.cobo.valde.emi.cajero.repository.ClienteRepositorySQLite;
import com.cobo.valde.emi.cajero.repository.DatabaseConfig;
import com.cobo.valde.emi.cajero.service.Cajero;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        DatabaseConfig databaseConfig = new DatabaseConfig("cajero.db");
        ClienteRepository repository = new ClienteRepositorySQLite(databaseConfig);

        if (repository.listarTodos().isEmpty()) {
            cargarDatosIniciales(repository);
        }

        new Cajero(repository).iniciar();
    }

    private static void cargarDatosIniciales(ClienteRepository repository) {
        Cliente cliente = new Cliente("Emiliano Valdes", "123456789", 3445);
        cliente.abrirCuentaAhorro(1234, BigDecimal.ZERO);
        cliente.abrirCuentaCorriente(1235, BigDecimal.ZERO, new BigDecimal("500.00"));
        cliente.abrirCuentaAhorro(1236, BigDecimal.ZERO);

        Cliente cliente2 = new Cliente("Juan Perez", "987654321", 1234);
        cliente2.abrirCuentaAhorro(5678, BigDecimal.ZERO);
        cliente2.abrirCuentaCorriente(5679, BigDecimal.ZERO, new BigDecimal("1000.00"));

        Cliente cliente3 = new Cliente("Maria Gomez", "456789123", 5678);
        cliente3.abrirCuentaAhorro(9012, BigDecimal.ZERO);

        repository.guardar(cliente);
        repository.guardar(cliente2);
        repository.guardar(cliente3);
    }
}
