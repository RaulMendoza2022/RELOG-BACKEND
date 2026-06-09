## Why

La aplicacion de escritorio reloj necesita un backend REST estable para registrar asistencias con DNI, fecha, hora, ubicacion y evidencia fotografica. La base MariaDB ya existe, por lo que el cambio debe integrarse con la tabla `ASISTENCIA` sin modificar automaticamente el esquema ni guardar imagenes como BLOB.

## What Changes

- Crear un proyecto Spring Boot para el backend REST si no existe una base previa en el directorio.
- Agregar `POST /api/asistencias` con request JSON validado mediante Bean Validation.
- Guardar la foto Base64 en disco bajo una carpeta base configurable, organizada por anio y mes.
- Persistir en MariaDB un registro en `ASISTENCIA` con la ruta relativa de la foto.
- Agregar manejo global de errores para validaciones, Base64 invalido, fallas de escritura y errores de persistencia.
- Documentar configuracion local, permisos Linux y una migracion SQL opcional para ampliar `ASISTENCIA.FOTO` a `varchar(255)`.
- No implementar autenticacion, JWT, usuarios ni roles en este cambio.

## Capabilities

### New Capabilities

- `asistencia-rest-api`: Registro REST de asistencias con foto almacenada en disco y persistencia en la tabla `ASISTENCIA`.

### Modified Capabilities

- Ninguna.

## Impact

- Nuevo endpoint publico `POST /api/asistencias`.
- Nuevas dependencias Spring Boot Web, Spring Data JPA, Bean Validation y MariaDB JDBC.
- Nueva configuracion externa de datasource y `app.fotos.base-path`.
- Escritura en el sistema de archivos del servidor Linux.
- Persistencia sobre la tabla MariaDB existente `ASISTENCIA`.
