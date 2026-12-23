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

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

La API de usuarios documentada expone:

- `POST /rooms/1/users`: crea un usuario y devuelve `201 Created` con el ID.
- `GET /rooms/1/users/{id}`: obtiene un usuario de la sala 1.
