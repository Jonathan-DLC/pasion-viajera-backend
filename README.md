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
