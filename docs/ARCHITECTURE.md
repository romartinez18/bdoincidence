## Arquitectura

El proyecto usa una arquitectura por capas con algunos elementos de puertos y adaptadores:

- **Controllers:** reciben y validan solicitudes HTTP (`controllers`).
- **Services:** coordinan reglas de negocio y persistencia (`services`).
- **Domain:** contiene las entidades y roles (`domain`).
- **Repositories:** acceso a H2 con Spring Data JPA (`repositories`).

## Iniciar los servicios

Desde la carpeta raíz del proyecto ejecutar:

```bash
docker compose -f docker/docker-compose.yml up --build
```

Compose inicia Spring Boot. Para detener los servicios se ejecuta el comando:

```bash
docker compose -f docker/docker-compose.yml down
```

Para ejecutar solo las pruebas se inicia Spring Boot y se ejecutan los tests con los comandos:

```bash
docker compose -f docker/docker-compose.yml up
mvn test
```

## Swagger / OpenAPI

Con Spring Boot en ejecución:

- Swagger UI: <http://localhost:8080/api/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/api/v3/api-docs>

La API de incidencias documentada expone:

- `GET /incidencias`: lista todas las incidencias creadas. Se pueden filtrar por los estados: ABIERTA, EN_CURSO, CERRADA
- `POST /incidencias`: crea una incidencia y devuelve `201 Created` con el ID.
- `PATCH /incidencias/{id}/estado`: cambia el estado de una incidencia y devuelve `200 Ok` cuando se cambio el estado, `409 Conflict` cuando se intenta cambiar el estado de una incidencia CERRADA y `404 Not Found` cuando se intenta cambiar el estado de una incidencia que no existe.
