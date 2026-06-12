# Proyecto: Backend Reloj de Asistencia

## Contexto

El backend expone una API REST para registrar asistencias enviadas por una aplicacion cliente de escritorio llamada reloj. La base de datos operacional ya existe en MariaDB y contiene la tabla `ASISTENCIA`.

## Tecnologias previstas

- Java 17.
- Spring Boot.
- Spring Web para API REST.
- Spring Data JPA para persistencia.
- Bean Validation para validar requests.
- MariaDB JDBC driver.
- Maven.

## Restricciones

- No guardar fotos como BLOB en la base de datos.
- Guardar en MariaDB solo la ruta relativa de la foto.
- No hardcodear credenciales ni URL de base de datos en codigo Java.
- No usar `ddl-auto=create` ni `ddl-auto=update`.
- No implementar JWT, login, usuarios ni roles en este cambio.
- Mantener arquitectura por capas.

## Base de datos existente

La tabla existente es `ASISTENCIA`:

```sql
CREATE TABLE ASISTENCIA (
  ID_ASISTENCIA int(11) NOT NULL AUTO_INCREMENT,
  DNI int(8) NOT NULL,
  FECHA date NOT NULL,
  HORA time NOT NULL,
  ID_HORARIO int(4) NOT NULL,
  FOTO varchar(100) DEFAULT NULL,
  PRIMARY KEY (ID_ASISTENCIA),
  KEY DNI (DNI)
);
```

La tabla real no contiene `id_ubicacion`; el backend debe persistir el horario en `ASISTENCIA.ID_HORARIO` y no debe modificar automaticamente la estructura de la base.

## Configuracion

La conexion a MariaDB y la carpeta base de fotos deben configurarse mediante `application.properties`, `application.yml` o variables de entorno. Los valores de prueba local no deben quedar hardcodeados en clases Java.
