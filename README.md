# Cajero automático

Aplicación de consola escrita en Java 21 que simula operaciones básicas de un cajero automático. Incluye cuentas de **ahorro** y **corriente** (con límite de sobregiro), historial de **movimientos** con `record`, precisión decimal con `BigDecimal` y acceso a datos desacoplado mediante el patrón **Repository**.

## Requisitos

- Java 21 o posterior
- Maven 3.8 o posterior

## Ejecutar

Desde la raíz del proyecto:

```bash
# Opción 1: ejecutar directamente con Maven
mvn compile exec:java

# Opción 2: empaquetar como JAR ejecutable
mvn clean package
java -jar target/cajero-automatico-1.0-SNAPSHOT.jar
```

También se puede abrir el proyecto como proyecto Maven en IntelliJ IDEA o VS Code y ejecutar `com.cobo.valde.emi.cajero.app.Main`.

## Flujo de uso

1. Ingresa el número de una cuenta y el PIN del cliente. Hay hasta **3 intentos** para autenticarse.
2. El sistema muestra las cuentas disponibles del cliente (indicando si son de **Ahorro** o **Corriente** y su límite de sobregiro).
3. Selecciona una opción del menú:
   - `1. Consultar saldo`
   - `2. Depositar`
   - `3. Retirar`
   - `4. Ver historial de movimientos`
   - `5. Salir`
4. Para cada operación, ingresa el número de una cuenta perteneciente al cliente y, si corresponde, el monto.

Las entradas deben ser numéricas. Los depósitos y retiros requieren un monto mayor que cero. En **Cuenta de Ahorro** no se permiten sobregiros; en **Cuenta Corriente** se permite retirar hasta `saldo + limiteSobregiro`.

## Clientes de prueba

Los clientes y sus cuentas se crean en `Main` usando `ClienteRepositoryMemoria`. Todas las cuentas de un cliente comparten su PIN.

| Cliente | PIN | Cuentas |
| --- | ---: | --- |
| Emiliano Valdes | `3445` | `1234` (Ahorro), `1235` (Corriente, sobregiro `$500.00`), `1236` (Ahorro) |
| Juan Perez | `1234` | `5678` (Ahorro), `5679` (Corriente, sobregiro `$1000.00`) |
| Maria Gomez | `5678` | `9012` (Ahorro) |

Las cuentas empiezan con saldo `0`. Los datos solo viven en memoria y se reinician al volver a ejecutar la aplicación.

## Estructura

- `app/Main.java`: configura el repositorio, crea los clientes/cuentas de prueba e inicia el cajero.
- `catalogo/ResultadoOperacion.java`: resultados posibles de depósito y retiro.
- `catalogo/TipoMovimiento.java`: tipos de movimiento (`DEPOSITO`, `RETIRO`).
- `model/Cliente.java`: administra las cuentas del cliente y delega las operaciones.
- `model/Cuenta.java`: clase abstracta base con `BigDecimal`, validación de PIN e historial de movimientos.
- `model/CuentaAhorro.java`: cuenta que no permite sobregiros.
- `model/CuentaCorriente.java`: cuenta con límite de sobregiro.
- `model/Movimiento.java`: `record` inmutable que representa un movimiento bancario.
- `repository/ClienteRepository.java`: interfaz de acceso a datos (Repository/DAO).
- `repository/ClienteRepositoryMemoria.java`: implementación en memoria de `ClienteRepository`.
- `service/Cajero.java`: gestiona autenticación, entradas y menú de consola.

Este proyecto es un ejercicio educativo: no persiste datos ni implementa medidas de seguridad para uso real.
