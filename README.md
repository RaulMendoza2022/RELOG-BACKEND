# Backend Reloj de Asistencia

API REST Spring Boot para registrar asistencias enviadas por la aplicacion cliente de escritorio reloj.

## Configuracion local

No hardcodear credenciales en codigo Java. Para pruebas locales se puede configurar con variables de entorno:

```bash
export DB_URL=jdbc:mariadb://192.168.154.233:3306/HOSPITAL
export DB_USERNAME=root
export DB_PASSWORD=rmendoza
export APP_FOTOS_BASE_PATH=/opt/reloj-asistencia/fotos
export JPA_SHOW_SQL=true
```

Si Spring Boot corre en la misma PC que MariaDB, `DB_URL` puede usar `localhost`:

```bash
export DB_URL=jdbc:mariadb://localhost:3306/HOSPITAL
```

La aplicacion usa `spring.jpa.hibernate.ddl-auto=none` porque la base ya existe.

## Permisos Linux para fotos

La aplicacion crea automaticamente carpetas por anio y mes, pero el usuario que ejecuta Spring Boot necesita permisos sobre la carpeta base.

```bash
sudo mkdir -p /opt/reloj-asistencia/fotos
sudo chown -R raul:raul /opt/reloj-asistencia
sudo chmod -R 750 /opt/reloj-asistencia
```

Si se ejecuta como servicio con otro usuario:

```bash
sudo chown -R springuser:springuser /opt/reloj-asistencia
sudo chmod -R 750 /opt/reloj-asistencia
```

## Endpoint

`POST /api/asistencias`

```bash
curl -X POST http://localhost:8080/api/asistencias \
  -H "Content-Type: application/json" \
  -d '{
    "dni": 30111222,
    "fecha": "2026-06-08",
    "hora": "10:45:30",
    "idHorario": 1,
    "fotoBase64": "/9j/4AAQSkZJRgABAQAAAQABAAD..."
  }'
```

Respuesta exitosa:

```json
{
  "idAsistencia": 15,
  "dni": 30111222,
  "apellido": "PEREZ",
  "nombre": "JUAN CARLOS",
  "fecha": "2026-06-08",
  "hora": "10:45:30",
  "idHorario": 1,
  "foto": "2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg",
  "mensaje": "Asistencia registrada correctamente"
}
```

## Tabla ASISTENCIA

La foto se guarda en disco y en MariaDB solo se persiste la ruta relativa en `FOTO`. El horario se persiste en `ID_HORARIO`; la tabla real no contiene `id_ubicacion`.

Si la longitud actual `varchar(100)` no alcanza para las rutas generadas, aplicar manualmente esta migracion:

```sql
ALTER TABLE ASISTENCIA MODIFY FOTO varchar(255) DEFAULT NULL;
```

No se aplica automaticamente desde la aplicacion.

Consulta de verificacion:

```sql
USE HOSPITAL;

SELECT ID_ASISTENCIA, DNI, FECHA, HORA, ID_HORARIO, FOTO
FROM ASISTENCIA
ORDER BY ID_ASISTENCIA DESC
LIMIT 5;
```
