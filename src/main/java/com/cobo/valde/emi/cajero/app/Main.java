package com.cobo.valde.emi.cajero.app;

import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.service.Cajero;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Cliente cliente = new Cliente("Emiliano Valdes", "123456789", 3445);
        cliente.abrirCuenta(1234, 0);
        cliente.abrirCuenta(1235, 0);
        cliente.abrirCuenta(1236, 0);

        Cliente cliente2 = new Cliente("Juan Perez", "987654321", 1234);
        cliente2.abrirCuenta(5678, 0);
        cliente2.abrirCuenta(5679, 0);

        Cliente cliente3 = new Cliente("Maria Gomez", "456789123", 5678);
        cliente3.abrirCuenta(9012, 0);

        List<Cliente> clientes = new ArrayList<>();
        clientes.add(cliente);
        clientes.add(cliente2);
        clientes.add(cliente3);

        new Cajero(clientes).iniciar();
    }
}