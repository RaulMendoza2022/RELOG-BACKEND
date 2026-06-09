## Context

El backend se desarrolla en un directorio actualmente vacio. La tabla `ASISTENCIA` ya existe en MariaDB y debe conservarse como fuente de verdad para registros de asistencia. La aplicacion cliente enviara fotos como Base64, pero la base de datos debe guardar solo rutas relativas.

## Goals / Non-Goals

**Goals:**

- Exponer `POST /api/asistencias` con JSON validado.
- Mapear la tabla existente `ASISTENCIA` sin que Hibernate cree o actualice tablas.
- Guardar fotos en disco bajo una carpeta base configurable.
- Organizar fotos en carpetas `yyyy/MM`.
- Guardar en `FOTO` solo la ruta relativa generada.
- Responder errores claros y consistentes.
- Documentar configuracion local, permisos Linux y migracion opcional.

**Non-Goals:**

- No implementar login, usuarios, roles ni JWT.
- No modificar automaticamente la tabla `ASISTENCIA`.
- No guardar imagenes como BLOB.
- No validar existencia del personal por DNI porque no se especifico una tabla de personal.

## Decisions

- Usar Spring Boot con arquitectura por capas (`controller`, `service`, `repository`, `entity`, `dto`, `exception`, `config`) para separar transporte HTTP, reglas de negocio, persistencia y almacenamiento de archivos.
- Usar `LocalDate` y `LocalTime` en DTOs y entidad para mapear correctamente `date` y `time`.
- Usar `@Column(name = "id_ubicacion")` para respetar el nombre mixto de la columna real.
- Usar `ddl-auto=none` para evitar cambios automaticos sobre una base existente.
- Exponer credenciales solo mediante propiedades y variables de entorno. `application.properties` incluira placeholders con valores por defecto no sensibles.
- Generar nombres de archivo con DNI, fecha, hora normalizada con guiones, ubicacion y un UUID corto para evitar colisiones.
- Limpiar prefijos `data:image/...;base64,` antes de decodificar para tolerar clientes que envien data URLs.
- Tratar Base64 invalido como `400 Bad Request` y fallas de escritura o persistencia como `500 Internal Server Error`.
- Proponer `ALTER TABLE ASISTENCIA MODIFY FOTO varchar(255) DEFAULT NULL;` como migracion documentada. No se ejecutara automaticamente.

## Risks / Trade-offs

- Ruta relativa mayor a 100 caracteres -> documentar migracion opcional a `varchar(255)` y mantener nombres razonablemente cortos.
- Permisos insuficientes en `/opt/reloj-asistencia/fotos` -> devolver error claro, registrar logs y documentar `mkdir`, `chown` y `chmod`.
- Foto Base64 grande -> el endpoint procesa el contenido en memoria; para esta primera version se acepta porque el cliente envia una foto por marca.
- Escritura de archivo exitosa y falla posterior de base -> puede quedar un archivo huerfano. Esta version prioriza simplicidad; la limpieza compensatoria puede agregarse luego si se requiere auditoria estricta.

## Migration Plan

1. Configurar MariaDB con `spring.datasource.*` en variables de entorno o archivo externo.
2. Crear carpeta base y permisos para el usuario que ejecuta Spring Boot.
3. Ejecutar la aplicacion con `spring.jpa.hibernate.ddl-auto=none`.
4. Probar `POST /api/asistencias` con una foto Base64 valida.
5. Revisar longitud real de `FOTO`; si es necesario, aplicar manualmente:

```sql
ALTER TABLE ASISTENCIA MODIFY FOTO varchar(255) DEFAULT NULL;
```

Rollback: detener la version nueva del backend y volver a la version anterior. Los registros insertados en `ASISTENCIA` y archivos ya guardados deben conservarse o auditarse manualmente segun politica local.

## Open Questions

- No se definio si el backend debe validar que el DNI exista en otra tabla de personal.
- No se definio un limite maximo de tamanio para `fotoBase64`.
