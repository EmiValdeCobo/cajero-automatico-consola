# Cajero automático

Aplicación de consola escrita en Java que simula operaciones básicas de un cajero automático. Los clientes pueden tener varias cuentas; pueden autenticarse con el número de cualquiera de sus cuentas y su PIN, y después consultar saldo, depositar o retirar dinero.

## Requisitos

- Java 21 o posterior
- Maven

## Ejecutar

Desde la raíz del proyecto:

```bash
mvn clean compile
java -cp target/classes com.cobo.valde.emi.cajero.app.Main
```

También se puede abrir el proyecto como proyecto Maven en un IDE y ejecutar `com.cobo.valde.emi.cajero.app.Main`.

## Flujo de uso

1. Ingresa el número de una cuenta y el PIN del cliente. Hay hasta tres intentos para autenticarse.
2. Selecciona una opción: consultar saldo, depositar, retirar o salir.
3. Para cada operación, ingresa el número de la cuenta del cliente y, si corresponde, el monto.

Las entradas deben ser numéricas. Los depósitos y retiros requieren un monto mayor que cero; los retiros también requieren saldo suficiente.

## Clientes de prueba

Los clientes y sus cuentas se crean en `Main`. Todas las cuentas de un cliente comparten su PIN.

| Cliente | PIN | Cuentas |
| --- | ---: | --- |
| Emiliano Valdes | `3445` | `1234`, `1235`, `1236` |
| Juan Perez | `1234` | `5678`, `5679` |
| Maria Gomez | `5678` | `9012` |

Las cuentas empiezan con saldo `0`. Los datos solo viven en memoria y se reinician al volver a ejecutar la aplicación.

## Estructura

- `model/Cliente.java`: administra las cuentas del cliente y delega las operaciones.
- `model/Cuenta.java`: valida el PIN y gestiona el saldo de una cuenta.
- `model/ResultadoOperacion.java`: resultados de depósito y retiro, como monto inválido o saldo insuficiente.
- `service/Cajero.java`: gestiona autenticación, entradas y menú de consola.
- `app/Main.java`: configura los clientes de prueba e inicia el cajero.

Este proyecto es un ejercicio educativo: no persiste datos ni implementa medidas de seguridad para uso real.
