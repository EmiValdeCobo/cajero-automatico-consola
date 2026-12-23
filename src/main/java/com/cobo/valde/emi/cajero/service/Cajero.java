package com.cobo.valde.emi.cajero.service;

import com.cobo.valde.emi.cajero.catalogo.ResultadoOperacion;
import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.model.Movimiento;
import com.cobo.valde.emi.cajero.repository.ClienteRepository;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Cajero {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ClienteRepository clienteRepository;

    public Cajero(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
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

        return clienteRepository.buscarPorCuentaYPin(numeroCuenta, pin).orElse(null);
    }

    private void mostrarMenuPrincipal(Scanner scanner, Cliente cliente) {
        System.out.println("Bienvenido, " + cliente.getNombre());
        System.out.println("Cuentas disponibles: " + cliente.getResumenCuentas());
        boolean continuar = true;
        while (continuar) {
            menu();
            int opcion = leerEntero(scanner, "Seleccione una opción: ");
            switch (opcion) {
                case 1 -> consultarSaldo(scanner, cliente);
                case 2 -> depositar(scanner, cliente);
                case 3 -> retirar(scanner, cliente);
                case 4 -> verMovimientos(scanner, cliente);
                case 5 -> continuar = false;
                default -> System.out.println("Opción no válida.");
            }
        }
        System.out.println("Gracias por usar el cajero.");
    }

    private void consultarSaldo(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        Optional<BigDecimal> saldo = cliente.consultarSaldo(numeroCuenta);
        if (saldo.isPresent()) {
            System.out.println("Saldo actual: $" + saldo.get());
        } else {
            System.out.println("La cuenta no pertenece a este cliente.");
        }
    }

    private void depositar(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        BigDecimal cantidad = leerMonto(scanner, "Ingrese la cantidad a depositar: ");
        ResultadoOperacion resultado = cliente.depositar(numeroCuenta, cantidad);
        mostrarResultadoOperacion(resultado);
        if (resultado == ResultadoOperacion.OK) {
            persistirUltimoMovimiento(cliente, numeroCuenta);
        }
    }

    private void retirar(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        BigDecimal cantidad = leerMonto(scanner, "Ingrese la cantidad a retirar: ");
        ResultadoOperacion resultado = cliente.retirar(numeroCuenta, cantidad);
        mostrarResultadoOperacion(resultado);
        if (resultado == ResultadoOperacion.OK) {
            persistirUltimoMovimiento(cliente, numeroCuenta);
        }
    }

    private void persistirUltimoMovimiento(Cliente cliente, int numeroCuenta) {
        BigDecimal nuevoSaldo = cliente.consultarSaldo(numeroCuenta).orElseThrow();
        List<Movimiento> movimientos = cliente.consultarMovimientos(numeroCuenta).orElse(List.of());
        if (!movimientos.isEmpty()) {
            Movimiento ultimo = movimientos.get(movimientos.size() - 1);
            clienteRepository.registrarMovimiento(numeroCuenta, nuevoSaldo, ultimo);
        }
        System.out.println("Saldo actual: $" + nuevoSaldo);
    }

    private void verMovimientos(Scanner scanner, Cliente cliente) {
        int numeroCuenta = leerEntero(scanner, "Ingrese el número de cuenta: ");
        Optional<List<Movimiento>> movimientosOpt = cliente.consultarMovimientos(numeroCuenta);
        if (movimientosOpt.isEmpty()) {
            System.out.println("La cuenta no pertenece a este cliente.");
            return;
        }

        List<Movimiento> movimientos = movimientosOpt.get();
        if (movimientos.isEmpty()) {
            System.out.println("No hay movimientos registrados para esta cuenta.");
            return;
        }

        System.out.println("--- Historial de movimientos ---");
        for (Movimiento m : movimientos) {
            System.out.printf("%s | %-8s | $%s%n",
                    m.fecha().format(FORMATO_FECHA),
                    m.tipo(),
                    m.monto());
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
        System.out.println("4. Ver historial de movimientos");
        System.out.println("5. Salir");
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

    private BigDecimal leerMonto(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Ingrese un monto numérico válido.");
            }
        }
    }
}
