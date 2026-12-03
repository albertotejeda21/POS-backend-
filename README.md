# POS-backend-

API REST para un punto de venta (México): ventas, inventario, turnos y corte de caja,
usuarios con roles. Proyecto de práctica, enfocado en corrección del dinero e
integridad de datos.

## Stack
Java 25 (JDK 21+), Spring Boot 4.1, Spring Security (JWT), Spring Data JPA,
PostgreSQL 16, Flyway, JUnit 5 + Testcontainers.

## Decisiones de diseño
- **Dinero en centavos enteros.** Precios con IVA incluido; el IVA se desglosa
  (`base = round_half_up(total*100/116)`, `IVA = total - base`) y se redondea
  **por línea**, no sobre el total.
- **El servidor manda:** el cliente solo envía `productId` y `quantity`.
  Cada línea guarda un snapshot de nombre, precio e impuesto.
- **Idempotencia:** el `id` de la venta lo genera el cliente; reenviar la misma
  venta no la duplica, y mismo `id` con otro contenido devuelve 409.
- **Inventario como libro de movimientos:** stock = suma; cancelar = movimiento inverso.
- **Folio por caja sin huecos** (contador con bloqueo pesimista), que además
  serializa ventas contra el cierre de turno.
- **Turnos y corte:** un turno abierto por caja (índice único parcial); el
  esperado se congela al cerrar.
- **Auditoría:** quién creó, canceló, abrió y cerró.
- **Seguridad:** JWT, BCrypt, roles OWNER/CASHIER.
- **Paquetes por funcionalidad**, sin dependencias circulares (`ShiftProvider`).

## Ejecutar
​```bash
docker compose up -d
./mvnw spring-boot:run
​```
Usuario inicial de práctica: configurado en `application.yml` (cámbialo).

## Pruebas
​```bash
./mvnw test      # requiere Docker (Testcontainers)
​```

## Endpoints principales
| Método | Ruta | Rol |
|---|---|---|
| POST | /api/auth/login | público |
| GET/POST | /api/products | lectura: todos; escritura: dueño |
| POST | /api/sales | autenticado |
| POST | /api/sales/{id}/cancel | dueño |
| POST | /api/shifts/open, /close | autenticado |
| GET/POST | /api/inventory/... | ver stock: todos; ajustes: dueño |

## Limitaciones conocidas
Solo efectivo, sin CFDI 4.0, sin límite de intentos de login ni revocación de
tokens, secretos de práctica en `application.yml`.
