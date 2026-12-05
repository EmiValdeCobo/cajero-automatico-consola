package com.cobo.valde.emi.cajero.service;

import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;

import java.util.List;
import java.util.OptionalDouble;
import java.util.Scanner;

public class Cajero {
    private final List<Cliente> clientes;

    public Cajero(List<Cliente> clientes) {
        this.clientes = clientes;
    }

    public void iniciar() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Bienvenido al cajero automático");

            Cliente clienteActual = null;
            for (int intento = 1; intento <= 3; intento++) {
                clienteActual = autenticarUsuario(scanner);
                if (clienteActual != null) {
                    break;
                }

                System.out.println("Cuenta o pin incorrectos.");
                if (intento < 3) {
                    System.out.println("Intentos restantes: " + (3 - intento));
                }
            }

            if (clienteActual == null) {
                System.out.println("Se agotaron los intentos, tu cuenta ha sido bloqueada contacta a soporte.");
                return;
            }

            mostrarMenuPrincipal(scanner, clienteActual);
        }
    }

    private Cliente autenticarUsuario(Scanner scanner) {
        int numeroCuenta = leerEntero(scanner, "Ingrese su numero de cuenta: ");
        int pin = leerEntero(scanner, "Ingrese su pin: ");

        for (Cliente cliente : clientes) {
            if (cliente.validarCuenta(numeroCuenta, pin)) {
                return cliente;
            }
        }
        return null;
    }

    private void mostrarMenuPrincipal(Scanner scanner, Cliente cliente) {
        System.out.println("Bienvenido, " + cliente.getNombre());
        System.out.println("Cuentas disponibles: " + cliente.getNumerosCuentas());
        boolean continuar = true;
        while (continuar) {
            menu();
            int opcion = leerEntero(scanner, "Seleccione una opción: ");
            switch (opcion) {
                case 1 -> consultarSaldo(scanner, cliente);
                case 2 -> depositar(scanner, cliente);
                case 3 -> retirar(scanner, cliente);
                case 4 -> continuar = false;
                default -> System.out.println("Opción no válida.");
            }
        }
        System.out.println("Gracias por usar el cajero.");
    }

    private void consultarSaldo(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        OptionalDouble saldo = cliente.consultarSaldo(numeroCuenta);
        if (saldo.isPresent()) {
            System.out.println("Saldo actual: " + saldo.getAsDouble());
        } else {
            System.out.println("La cuenta no pertenece a este cliente.");
        }
    }

    private void depositar(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        double cantidad = leerDouble(scanner, "Ingrese la cantidad a depositar: ");
        ResultadoOperacion resultado = cliente.depositar(numeroCuenta, cantidad);
        mostrarResultadoOperacion(resultado);
        if (resultado == ResultadoOperacion.OK) {
            System.out.println("Saldo actual: " + cliente.consultarSaldo(numeroCuenta).getAsDouble());
        }
    }

    private void retirar(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        double cantidad = leerDouble(scanner, "Ingrese la cantidad a retirar: ");
        ResultadoOperacion resultado = cliente.retirar(numeroCuenta, cantidad);
        mostrarResultadoOperacion(resultado);
        if (resultado == ResultadoOperacion.OK) {
            System.out.println("Saldo actual: " + cliente.consultarSaldo(numeroCuenta).getAsDouble());
        }
    }

    private void mostrarResultadoOperacion(ResultadoOperacion resultado) {
        switch (resultado) {
            case OK -> System.out.println("Operación realizada correctamente.");
            case CUENTA_NO_ENCONTRADA -> System.out.println("La cuenta no pertenece a este cliente.");
            case MONTO_INVALIDO -> System.out.println("El monto debe ser un número válido mayor que cero.");
            case SALDO_INSUFICIENTE -> System.out.println("Saldo insuficiente.");
        }
    }

    private void menu() {
        System.out.println("\n1. Consultar saldo");
        System.out.println("2. Depositar");
        System.out.println("3. Retirar");
        System.out.println("4. Salir");
    }

    private int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Ingrese un número entero.");
            }
        }
    }

    private double leerDouble(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim());
                if (!Double.isFinite(valor)) {
                    throw new NumberFormatException("El valor debe ser finito.");
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Ingrese un número decimal.");
            }
        }
    }
}
