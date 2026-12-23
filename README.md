# Gestión de incidencias — BDO

Aplicación web para registrar, consultar y gestionar incidencias técnicas de un equipo de soporte.

El proyecto expone una API REST desarrollada con Java y Spring Boot, utiliza Spring Data JPA para la persistencia y H2 como base de datos relacional en memoria. 

## 1. Tecnologías

| Tecnología | Uso |
|---|---|
| Java 17 | Lenguaje |
| Spring Boot 4.2.0 | Framework |
| Spring Web MVC | API REST |
| Spring Data JPA | Persistencia |
| Hibernate | ORM |
| H2 | Base de datos en memoria |
| Flyway | Migraciones SQL |
| Maven | Gestión y construcción |
| Docker Compose | Ejecución local en contenedor |

## 2. Funcionalidades

- Crear incidencias con estado inicial `ABIERTA`.
- Consultar todas las incidencias.
- Filtrar incidencias por estado.
- Cambiar el estado de una incidencia.
- Impedir que una incidencia cerrada vuelva a abrirse.
- Asignar opcionalmente un usuario a una incidencia.
- Devolver errores mediante un formato JSON uniforme.

## 3. Arquitectura

Se utiliza una arquitectura monolítica en capas:

- **Controller:** gestiona las peticiones HTTP y las respuestas REST.
- **Service:** implementa los casos de uso y las reglas de negocio.
- **Repository:** proporciona el acceso a los datos mediante Spring Data JPA.
- **Domain:** contiene las entidades y enumeraciones.
- **DTO:** define los contratos de entrada y salida de la API.
- **Exceptions:** contiene las excepciones de negocio y el tratamiento global de errores.

La regla de que una incidencia cerrada no puede reabrirse se implementa en la capa de servicio, evitando que dependa del controlador o del frontend.

### Documentación técnica

- [Especificaciones funcionales y técnicas](docs/SPECS.md)
- [Arquitectura y diseño](ARCHITECTURE.md)
- [Architecture Decision Records](docs/adr/)

## 4. Modelo de datos

### Usuario

| Campo | Tipo | Descripción |
|---|---|---|
| id | BIGINT | Identificador |
| nombre | VARCHAR(120) | Nombre del usuario |
| email | VARCHAR(254) | Correo electrónico único |

### Incidencia

| Campo | Tipo | Descripción |
|---|---|---|
| id | BIGINT | Identificador |
| titulo | VARCHAR(100) | Título |
| descripcion | CLOB | Descripción |
| prioridad | VARCHAR(10) | BAJA, MEDIA o ALTA |
| estado | VARCHAR(12) | ABIERTA, EN_CURSO o CERRADA |
| fecha_creacion | TIMESTAMP | Fecha de creación |
| usuario_id | BIGINT | Usuario asignado, opcional |

Relación: un usuario puede estar asociado a varias incidencias. Una incidencia puede no tener usuario asignado.

## 5. Base de datos y migraciones

Se utiliza H2 en memoria para evitar la necesidad de instalar o administrar un servidor de base de datos.

Flyway administra el esquema y los datos iniciales mediante migraciones SQL versionadas.

Ubicación:

```text
src/main/resources/db/migration/
└── V1__schema_init.sql
```

Al iniciar la aplicación:

1. Spring Boot inicializa H2.
2. Flyway ejecuta las migraciones pendientes.
3. Se crean las tablas, restricciones y datos de ejemplo.
4. Hibernate valida las entidades frente al esquema mediante `ddl-auto: validate`.

La base de datos se mantiene en memoria durante la ejecución de la aplicación. Los datos se pierden al detener el proceso.

## 6. Requisitos previos

Para ejecutar el proyecto localmente:

- JDK 17.
- Maven o Maven Wrapper.
- Docker y Docker Compose (opcional).

## 7. Ejecución local

Clonar el repositorio:

```bash
git clone https://github.com/romartinez18/bdoincidence.git
cd bdoincidence
```

Ejecutar los tests:

```bash
./mvnw test
```

En Windows:

```cmd
mvnw.cmd test
```

Arrancar la aplicación:

```bash
./mvnw spring-boot:run
```

En Windows:

```cmd
mvnw.cmd spring-boot:run
```

La aplicación frontend estará disponible en:

```text
http://localhost:8080/api
```

Comprobar el estado:

```text
http://localhost:8080/api/actuator/health
```

La url de la UI swagger está en:

```text
http://localhost:8080/api/swagger-ui/index.html
```


## 8. Ejecución con Docker Compose

El proyecto puede ejecutarse mediante Docker Compose, sin levantar un contenedor independiente para H2.

Desde la carpeta raiz del proyecto ejecutar:

```bash
docker compose -f docker/docker-compose.yml up
```

La aplicación estará disponible en:

```text
http://localhost:8080/api
```

H2 se ejecuta dentro de la JVM de Spring Boot. Flyway realiza las migraciones durante el arranque.

## 9. API REST

Todos los endpoints utilizan el prefijo `/api`.

### Crear incidencia

```http
POST /api/incidencias
Content-Type: application/json
```

Ejemplo:

```json
{
  "titulo": "Error al iniciar sesión",
  "descripcion": "El usuario no puede acceder.",
  "prioridad": "ALTA",
  "usuarioAsignadoId": 1
}
```

El estado inicial y la fecha de creación son asignados por el servidor.

Respuesta esperada: `201 Created`.

### Listar incidencias

```http
GET /api/incidencias
```

