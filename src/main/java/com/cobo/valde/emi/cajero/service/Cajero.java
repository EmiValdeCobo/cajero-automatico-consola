package com.cobo.valde.emi.cajero.service;

import com.cobo.valde.emi.cajero.model.Cliente;

import java.util.List;
import java.util.Scanner;

public class Cajero {
    private final List<Cliente> clientes;

    public Cajero(List<Cliente> clientes) {
        this.clientes = clientes;
    }

    public void iniciar() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Bienvenido al cajero automático");

        Cliente clienteActual = null;
        for (int intento = 1; intento <= 3; intento++) {
            int cuenta = leerEntero(scanner, "Ingrese su numero de cuenta: ");
            int pin = leerEntero(scanner, "Ingrese su pin: ");

            clienteActual = autenticar(cuenta, pin);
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

        System.out.println("Bienvenido, " + clienteActual.getNombre());
        boolean continuar = true;
        while (continuar) {
            menu();
            int opcion = leerEntero(scanner, "Seleccione una opción: ");
            switch (opcion) {
                case 1:
                    System.out.println("Saldo actual: " + clienteActual.getCuentaCliente().getSaldo());
                    break;
                case 2:
                    double deposito = leerDouble(scanner, "Ingrese la cantidad a depositar: ");
                    if (clienteActual.getCuentaCliente().depositar(deposito)) {
                        System.out.println("Depósito realizado. Saldo actual: "
                                + clienteActual.getCuentaCliente().getSaldo());
                    } else {
                        System.out.println("Depósito rechazado. Ingrese una cantidad válida mayor que cero.");
                    }
                    break;
                case 3:
                    double retiro = leerDouble(scanner, "Ingrese la cantidad a retirar: ");
                    if (clienteActual.getCuentaCliente().retirar(retiro)) {
                        System.out.println("Retiro realizado. Saldo actual: "
                                + clienteActual.getCuentaCliente().getSaldo());
                    } else {
                        System.out.println("Retiro rechazado. Verifique la cantidad y el saldo disponible.");
                    }
                    break;
                case 4:
                    continuar = false;
                    System.out.println("Gracias por usar el cajero.");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private void menu() {
        System.out.println("\n1. Consultar saldo");
        System.out.println("2. Depositar");
        System.out.println("3. Retirar");
        System.out.println("4. Salir");
    }

    private Cliente autenticar(int cuenta, int pin) {
        for (Cliente cliente : clientes) {
            if (cliente.validarCuenta(cuenta, pin)) {
                return cliente;
            }
        }
        return null;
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
