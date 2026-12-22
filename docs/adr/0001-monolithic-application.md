# ADR-0001: Arquitectura monolitica por capas

**Estado:** Aceptado
**Fecha:** 2026-12-22  
**Owner:** Arquitectura de producto
**Revisores:** equipo de desarrollo.

## Contexto y fuerzas

La aplicación de BDO de las incidencias debe de permitir gestionar las incidencias, los usuarios y las operaciones que esten relacionadas. 

Para esta prueba se necesita una aplicación con una arquitectura sencilla, que sea mantenible, escalable sin agregar complejidad a la misma. No son necesarios microservicios que le puedan agregar mayor complejidad al sistema.

## Decisión

Se define una arquitectura monolitica por capas organizada por los siguientes paquetes:

- controllers: controladores que recibiran las solicitudes rest y devolveran las respuestas de los servicios.
- services: servicios que implementan la capa de negocio.
- constants: definición de constantes.
- repositories: capa de repositorios para la gestión de la base de datos.
- adapters: interfaces que definen los contratos de la capa de negocio.

## Alternativas consideradas

- Monolito modular permanente: menor coste y transacciones simples; escala y despliegue comunes.
- Microservicio por entidad: descartado porque acopla el diseño al esquema de datos y aumenta llamadas.
- Límites por capacidad con extracción progresiva: elegido; permite evolucionar con evidencia y ownership.

## Consecuencias

### Positivas:

- Menor complejidad operativa.
- Despliegue sencillo.
- Separación clara de responsabilidades.
- Facilidad para agregar nuevas funcionalidades.

### Negativas:

- Los componentes se despliegan conjuntamente.
- El escalado se realiza sobre la aplicación completa.
- Es necesario mantener límites claros entre capas para evitar acoplamiento.