## Why

El registro de asistencia actualmente persiste cualquier DNI recibido y guarda la foto antes de confirmar que el empleado exista. Esto puede generar asistencias asociadas a DNIs invalidos y archivos de foto sin registro de empleado real.

## What Changes

- Agregar mapeo JPA de la tabla existente `PERSONAL` usando solo `DNI`, `APELLIDO`, `NOMBRE` y `ESTADO`.
- Validar el DNI contra `PERSONAL` antes de guardar la foto y antes de insertar en `ASISTENCIA`.
- Responder `404 Not Found` con codigo `EMPLEADO_NO_EXISTE` cuando el DNI no exista.
- Responder `409 Conflict` con codigo `EMPLEADO_INACTIVO` cuando el empleado tenga `ESTADO` informado y distinto de `A`.
- Mantener compatible el flujo existente para empleados existentes, incluyendo guardado de foto en `/opt/reloj-asistencia/fotos` organizado por anio y mes.
- Agregar `apellido` y `nombre` a la respuesta exitosa de `POST /api/asistencias` sin eliminar campos existentes.

## Estado

La validacion de `ESTADO` se implementa de forma conservadora: solo bloquea cuando `ESTADO` tiene un valor no vacio y distinto de `A`. Si hay registros historicos con `ESTADO` nulo o vacio, no se bloquean para no interrumpir el flujo actual por una suposicion de datos.

## Impact

- Nuevo repositorio `PersonalRepository`.
- Nueva entidad `Personal` mapeada a la tabla existente `PERSONAL`.
- Nuevas excepciones de regla de negocio para empleado inexistente e inactivo.
- Modificacion del servicio de asistencia para consultar `PERSONAL` antes de guardar la foto.
- Cambio aditivo en el DTO de respuesta.
- Sin cambios de esquema, sin nuevas tablas y sin cambios en `spring.jpa.hibernate.ddl-auto=none`.
