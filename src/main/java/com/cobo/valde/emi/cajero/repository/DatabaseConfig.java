package com.cobo.valde.emi.cajero.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {
    private final String url;

    public DatabaseConfig(String archivoDb) {
        this.url = "jdbc:sqlite:" + archivoDb;
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return connection;
    }

    public void inicializarEsquema() {
        String sqlClientes = """
                CREATE TABLE IF NOT EXISTS clientes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    identificacion TEXT NOT NULL UNIQUE,
                    pin INTEGER NOT NULL
                );
                """;

        String sqlCuentas = """
                CREATE TABLE IF NOT EXISTS cuentas (
                    numero_cuenta INTEGER PRIMARY KEY,
                    cliente_id INTEGER NOT NULL,
                    tipo TEXT NOT NULL,
                    saldo TEXT NOT NULL,
                    limite_sobregiro TEXT NOT NULL DEFAULT '0',
                    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE
                );
                """;

        String sqlMovimientos = """
                CREATE TABLE IF NOT EXISTS movimientos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero_cuenta INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    monto TEXT NOT NULL,
                    FOREIGN KEY (numero_cuenta) REFERENCES cuentas(numero_cuenta) ON DELETE CASCADE
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlClientes);
            stmt.execute(sqlCuentas);
            stmt.execute(sqlMovimientos);
        } catch (SQLException e) {
            throw new RuntimeException("Error al inicializar el esquema de la base de datos SQLite.", e);
        }
    }
}
