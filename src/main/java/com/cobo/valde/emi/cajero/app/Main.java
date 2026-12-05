package com.cobo.valde.emi.cajero.app;

import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.service.Cajero;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Cliente cliente = new Cliente("Emiliano Valdes", "123456789", 1234, 3445);
        Cliente cliente2 = new Cliente("Juan Perez", "987654321", 5678, 1234);
        Cliente cliente3 = new Cliente("Maria Gomez", "456789123", 9012, 5678);

        List<Cliente> clientes = new ArrayList<>();
        clientes.add(cliente);
        clientes.add(cliente2);
        clientes.add(cliente3);

        new Cajero(clientes).iniciar();
    }
}