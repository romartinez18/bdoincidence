# Especificación funcional y técnica — Prueba Java Middle (BDO)

## 1. Objetivo

Desarrollar una pequeña aplicación web Java para registrar y consultar incidencias técnicas de un equipo de soporte.

La solución debe permitir:
- Registrar incidencias.
- Consultar incidencias.
- Filtrar incidencias por estado.
- Cambiar el estado de una incidencia, respetando la regla de que una incidencia cerrada no puede reabrirse.

## 2. Condiciones de realización y entrega

| Aspecto | Requisito |
|---|---|
| Java | Java 11 o Java 17. |
| Persistencia | Base de datos relacional. H2 en memoria es suficiente. |
| Frontend | HTML, CSS y JavaScript. |
| Framework | Libre: Spring Boot, Jakarta EE u otro que se domine. |

## 2. Modelo de datos

### 2.1 Incidencia

| Campo | Descripción | Restricción indicada |
|---|---|---|
| `id` | Identificador | No se especifica estrategia de generación. |
| `titulo` | Título de la incidencia | Obligatorio, máximo 100 caracteres. |
| `descripcion` | Descripción | No se indica obligatoriedad ni longitud máxima. |
| `prioridad` | Prioridad | Valores: `BAJA`, `MEDIA`, `ALTA`. |
| `estado` | Estado | Valores: `ABIERTA`, `EN_CURSO`, `CERRADA`. |
| `fechaCreacion` | Fecha de creación | Debe almacenarse; no se especifica formato ni zona horaria. |
| `usuarioAsignado` | Usuario asignado | Opcional. |

### 3.2 Usuario

| Campo | Descripción | Restricción indicada |
|---|---|---|
| `id` | Identificador | No se especifica estrategia de generación. |
| `nombre` | Nombre | Sin restricciones adicionales indicadas. |
| `email` | Correo electrónico | Sin restricciones adicionales indicadas. |

### 3.3 Base de datos

Entregarse en **un único script SQL** que incluye:
1. Las dos tablas.
2. Sus claves primarias.
3. La clave foránea entre incidencia y usuario.
4. Las restricciones que se consideren apropiadas.
5. Unos pocos datos de ejemplo.

La relación implícita es que una incidencia puede tener un usuario asignado opcionalmente. Por tanto, la referencia a usuario debe admitir `NULL`.

## 4. API REST

Todos los endpoints se encuentran bajo `/api`.

### 4.1 Crear incidencia

`POST /api/incidencias`

- Crea una incidencia.
- El estado inicial debe ser `ABIERTA`.
- Respuesta de éxito: `201 Created`.
- Si los datos no son válidos: `400 Bad Request`.

El enunciado no especifica el cuerpo JSON exacto ni la forma de representar el usuario asignado. La implementación debe definirlo y documentarlo.

### 4.2 Listar incidencias

`GET /api/incidencias`

- Devuelve la lista de incidencias.
- Admite un filtro opcional por estado.
- El enunciado no fija el nombre del parámetro de consulta ni el formato exacto de respuesta.

### 4.3 Cambiar estado

`PATCH /api/incidencias/{id}/estado`

- Cambia el estado de una incidencia.
- Si la incidencia está en estado `CERRADA`, no se puede reabrir.
- Si se intenta reabrir una incidencia cerrada, responder `409 Conflict`.
- Si la incidencia no existe, responder `404 Not Found`.

El enunciado no detalla otras transiciones de estado permitidas o prohibidas. No deben asumirse restricciones adicionales sin documentarlas como decisiones de implementación.

### 4.4 Formato de errores

Los errores deben devolverse en un **formato JSON coherente en toda la API**. El PDF no define los nombres de los campos ni un esquema concreto.

## 5. Requisitos técnicos del backend

1. Separación en capas:
   - Controlador.
   - Servicio.
   - Acceso a datos.
2. Dos tests unitarios de la capa de servicio con JUnit 5.
3. Uno de los tests debe cubrir la regla de negocio de que una incidencia cerrada no puede reabrirse.

## 6. Frontend

Tecnologías: HTML, CSS y JavaScript nativo, **sin frameworks**.

Requisitos:
1. Una página que muestre las incidencias en una tabla.
2. La tabla debe consumir la API mediante `fetch`.
3. Debe existir un desplegable para filtrar por estado.
4. El filtro debe aplicarse sin recargar la página.
5. Debe mostrarse un mensaje claro si falla la API.

### Funcionalidad opcional

Solo si queda tiempo, se puede añadir un formulario para crear incidencias.

El diseño visual no se puntúa más allá de que sea limpio y usable.

## 7. Entrega

Se debe entregar:

1. Enlace a un repositorio Git con acceso para el equipo.
   - Se valoran commits pequeños y mensajes claros.
   - No es necesario entregar todo en un único commit final.
2. Un `README.md` que explique:
   - Cómo arrancar la aplicación.
   - Cómo ejecutar los tests (idealmente con un único comando).
   - Decisiones técnicas principales y sus motivos.
   - Funcionalidades pendientes o mejoras que se harían con más tiempo.
   - Partes en las que se haya utilizado IA, si aplica.
3. Responder al correo de recepción del documento con el enlace al repositorio antes de finalizar el plazo.

## 8. Sesión de revisión

Duración total: **40 minutos**, por videollamada.

| Bloque | Duración | Contenido |
|---|---:|---|
| Presentación y defensa | 20 min | Mostrar la aplicación funcionando y explicar estructura, modelo de datos, API, tests y aportación de la IA. |
| Cambio en directo | 5 min | Realizar una pequeña modificación sobre el propio código. |
| Preguntas técnicas | 15 min | Conversación sobre Java, SQL, REST, JavaScript, Git, Jenkins y Sonar. |

Preparación indicada:
- Tener el proyecto abierto y funcionando en el equipo.
- Compartir pantalla.
- No es necesario preparar diapositivas.

Si existe alguna duda sobre el enunciado, BDO prefiere que se consulte antes de asumir. Si algo no está especificado, se debe tomar una decisión razonable y anotarla en el README.

## 9. Puntos no definidos expresamente por el enunciado

Los siguientes detalles quedan a criterio de implementación y conviene documentarlos:
- Framework y versión concreta.
- Estructura y nombres de paquetes.
- Esquema JSON de entrada y salida.
- Nombre del parámetro de filtro por estado.
- Si la lista se ordena y con qué criterio.
- Política de transiciones de estado más allá de impedir reabrir una incidencia cerrada.
- Longitudes y nulabilidad de descripción, nombre y email.
- Estrategia de generación de identificadores.
- Tipo SQL y formato de `fechaCreacion`.
- Tratamiento de un `usuarioAsignado` inexistente.
- Si se implementa o no el formulario opcional.

