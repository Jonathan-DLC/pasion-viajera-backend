# Pasión Viajera · Backend

API REST de la agencia de viajes Pasión Viajera, desarrollada con Spring Boot y PostgreSQL.

## Integrantes

Jonathan David Lozano Calderón

Alexis Rodriguez Betancur

Juan Sebastian Garcia Gonzalez

Luis Stevan Quijano Perilla

Jimmy Andrés Peralta Gordillo

## Evidencia de la tarea 13

Probamos la API en Swagger UI con PostgreSQL y datos de demostración.

### Consultamos un destino

`GET /api/destinos/1` respondió **`200 OK`** con los datos de Cartagena de Indias.

![Respuesta 200 con los datos de Cartagena de Indias](docs/evidencia-tarea-13/consulta-destino.jpg)

### Verificamos el acceso con JWT

Iniciamos sesión con `POST /api/login` y usamos el token para consultar `GET /api/cuenta`. La API respondió **`200 OK`** con el perfil del administrador de prueba.

![Respuesta 200 con el perfil del administrador de prueba](docs/evidencia-tarea-13/cuenta-jwt.jpg)

### Creamos un paquete

`POST /api/paquetes` respondió **`201 Created`** con el ID `16` del paquete de prueba de San Andrés, su precio, duración y cupos.

![Respuesta 201 con el paquete de San Andrés creado](docs/evidencia-tarea-13/crear-paquete.jpg)

## Pasarela de pago simulada

La API incluye una pasarela de pago de demostración: no se conecta con bancos ni mueve dinero, pero sigue el flujo de una pasarela real (sesión de pago, cobro, verificación asíncrona y comprobante).

| Endpoint | Quién | Qué hace |
|---|---|---|
| `POST /api/reservas/{id}/checkout` | Dueño de la reserva | Abre (o reutiliza) una sesión de pago `PENDIENTE` por el saldo pendiente y devuelve su referencia `PV-{reserva}-XXXXXXXX`. |
| `GET /api/pagos/{referencia}` | Dueño, Administrador o Agente | Consulta la sesión o el resultado, con los datos del comprobante. |
| `POST /api/pagos/{referencia}/procesar` | Dueño de la reserva | Envía tarjeta, PSE o Nequi a la pasarela y aplica el resultado. |
| `GET /api/pagos/bancos-pse` | Con sesión | Bancos disponibles para PSE. |
| `POST /api/reservas/{id}/pagos` | Administrador o Agente | Registra un pago manual (efectivo, oficina). |

Reglas:

- El monto sale siempre de la base de datos (saldo = total − pagos aprobados), nunca del navegador.
- Pago `APROBADO` que completa el saldo: la reserva pasa a `CONFIRMADA`.
- Pago `EN_PROCESO`: una tarea programada (`RevisionPagosProgramada`) lo resuelve, como haría el webhook de una pasarela real. Mientras tanto no se puede abrir otro pago ni cancelar la reserva.
- Cancelar una reserva pagada marca sus pagos como `REEMBOLSADO` (reembolso simulado) y devuelve los cupos.
- Las sesiones sin usar vencen a los 30 minutos (`EXPIRADO`).
- Solo se guardan los últimos 4 dígitos y la franquicia; nunca el número completo ni el CVV.

Estados de `pagos.estado_pago`: `PENDIENTE`, `EN_PROCESO`, `APROBADO`, `RECHAZADO`, `REEMBOLSADO`, `EXPIRADO`.

Configuración opcional (variables de entorno): `PAGO_MINUTOS_SESION` (30), `PAGO_SEGUNDOS_VERIFICACION` (15), `PAGO_INTERVALO_REVISION_MS` (10000) y `PAGO_ESTADO_INICIAL` (estado de los pagos manuales, `APROBADO`).

La migración de la tabla `pagos` está en `db/migraciones/001_pasarela_simulada.sql` (solo agrega columnas e índices).
