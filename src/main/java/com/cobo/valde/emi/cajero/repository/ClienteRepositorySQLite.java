package com.cobo.valde.emi.cajero.repository;

import com.cobo.valde.emi.cajero.catalogo.TipoMovimiento;
import com.cobo.valde.emi.cajero.model.Cliente;
import com.cobo.valde.emi.cajero.model.Cuenta;
import com.cobo.valde.emi.cajero.model.CuentaAhorro;
import com.cobo.valde.emi.cajero.model.CuentaCorriente;
import com.cobo.valde.emi.cajero.model.Movimiento;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteRepositorySQLite implements ClienteRepository {
    private static final String TIPO_AHORRO = "AHORRO";
    private static final String TIPO_CORRIENTE = "CORRIENTE";

    private final DatabaseConfig databaseConfig;

    public ClienteRepositorySQLite(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
        this.databaseConfig.inicializarEsquema();
    }

    @Override
    public void guardar(Cliente cliente) {
        String sqlCliente = "INSERT INTO clientes (nombre, identificacion, pin) VALUES (?, ?, ?)";
        String sqlCuenta = """
                INSERT INTO cuentas (numero_cuenta, cliente_id, tipo, saldo, limite_sobregiro)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = databaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psCliente = conn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psCuenta = conn.prepareStatement(sqlCuenta)) {

                psCliente.setString(1, cliente.getNombre());
                psCliente.setString(2, cliente.getIdentificacion());
                psCliente.setInt(3, cliente.getPin());
                psCliente.executeUpdate();

                int clienteId;
                try (ResultSet keys = psCliente.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo obtener el ID del cliente insertado.");
                    }
                    clienteId = keys.getInt(1);
                }

                for (Cuenta cuenta : cliente.getCuentas()) {
                    psCuenta.setInt(1, cuenta.getNumeroCuenta());
                    psCuenta.setInt(2, clienteId);
                    if (cuenta instanceof CuentaCorriente corriente) {
                        psCuenta.setString(3, TIPO_CORRIENTE);
                        psCuenta.setString(5, corriente.getLimiteSobregiro().toPlainString());
                    } else {
                        psCuenta.setString(3, TIPO_AHORRO);
                        psCuenta.setString(5, "0");
                    }
                    psCuenta.setString(4, cuenta.getSaldo().toPlainString());
                    psCuenta.addBatch();
                }
                psCuenta.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el cliente en SQLite.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorCuentaYPin(int numeroCuenta, int pin) {
        String sql = """
                SELECT c.id, c.nombre, c.identificacion, c.pin
                FROM clientes c
                JOIN cuentas cta ON cta.cliente_id = c.id
                WHERE cta.numero_cuenta = ? AND c.pin = ?
                LIMIT 1
                """;

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numeroCuenta);
            ps.setInt(2, pin);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                int clienteId = rs.getInt("id");
                Cliente cliente = new Cliente(
                        rs.getString("nombre"),
                        rs.getString("identificacion"),
                        rs.getInt("pin")
                );
                cargarCuentas(conn, clienteId, cliente);
                return Optional.of(cliente);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar cliente en SQLite.", e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        String sql = "SELECT id, nombre, identificacion, pin FROM clientes";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int clienteId = rs.getInt("id");
                Cliente cliente = new Cliente(
                        rs.getString("nombre"),
                        rs.getString("identificacion"),
                        rs.getInt("pin")
                );
                cargarCuentas(conn, clienteId, cliente);
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar clientes desde SQLite.", e);
        }
        return clientes;
    }

    @Override
    public void registrarMovimiento(int numeroCuenta, BigDecimal nuevoSaldo, Movimiento movimiento) {
        String sqlUpdateSaldo = "UPDATE cuentas SET saldo = ? WHERE numero_cuenta = ?";
        String sqlInsertMov = """
                INSERT INTO movimientos (numero_cuenta, fecha, tipo, monto)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = databaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psSaldo = conn.prepareStatement(sqlUpdateSaldo);
                 PreparedStatement psMov = conn.prepareStatement(sqlInsertMov)) {

                psSaldo.setString(1, nuevoSaldo.toPlainString());
                psSaldo.setInt(2, numeroCuenta);
                psSaldo.executeUpdate();

                psMov.setInt(1, numeroCuenta);
                psMov.setString(2, movimiento.fecha().toString());
                psMov.setString(3, movimiento.tipo().name());
                psMov.setString(4, movimiento.monto().toPlainString());
                psMov.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al persistir movimiento en SQLite.", e);
        }
    }

    private void cargarCuentas(Connection conn, int clienteId, Cliente cliente) throws SQLException {
        String sql = "SELECT numero_cuenta, tipo, saldo, limite_sobregiro FROM cuentas WHERE cliente_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int numero = rs.getInt("numero_cuenta");
                    String tipo = rs.getString("tipo");
                    BigDecimal saldo = new BigDecimal(rs.getString("saldo"));
                    BigDecimal limite = new BigDecimal(rs.getString("limite_sobregiro"));

                    Cuenta cuenta = TIPO_CORRIENTE.equals(tipo)
                            ? new CuentaCorriente(numero, cliente.getPin(), saldo, limite)
                            : new CuentaAhorro(numero, cliente.getPin(), saldo);

                    cargarMovimientos(conn, cuenta);
                    cliente.cargarCuenta(cuenta);
                }
            }
        }
    }

    private void cargarMovimientos(Connection conn, Cuenta cuenta) throws SQLException {
        String sql = "SELECT fecha, tipo, monto FROM movimientos WHERE numero_cuenta = ? ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cuenta.getNumeroCuenta());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimiento mov = new Movimiento(
                            LocalDateTime.parse(rs.getString("fecha")),
                            TipoMovimiento.valueOf(rs.getString("tipo")),
                            new BigDecimal(rs.getString("monto"))
                    );
                    cuenta.cargarMovimiento(mov);
                }
            }
        }
    }
}
