package com.cobo.valde.emi.cajero.app;

import com.cobo.valde.emi.cajero.model.Cliente;

public class Main {
    public static void main(String[] args) {
        Cliente cliente = new Cliente("Emiliano Valdes", "123456789", 1234, 3445);
        Cliente cliente2 = new Cliente("Juan Perez", "987654321", 5678, 1234);
        Cliente cliente3 = new Cliente("Maria Gomez", "456789123", 9012, 5678);

    }
}