## ADDED Requirements

### Requirement: Registrar asistencia por API REST
El sistema SHALL exponer `POST /api/asistencias` con `Content-Type: application/json` para recibir `dni`, `fecha`, `hora`, `idUbicacion` y `fotoBase64`.

#### Scenario: Registro exitoso
- **WHEN** el cliente envia un request valido a `POST /api/asistencias`
- **THEN** el sistema responde `201 Created` con `idAsistencia`, `dni`, `fecha`, `hora`, `idUbicacion`, `foto` y `mensaje`

### Requirement: Validar request de asistencia
El sistema SHALL validar que `dni`, `fecha`, `hora`, `idUbicacion` y `fotoBase64` sean obligatorios, que `dni` e `idUbicacion` sean positivos, y que `fotoBase64` no este vacio.

#### Scenario: Request con campos faltantes o invalidos
- **WHEN** el cliente envia campos faltantes, vacios o valores no positivos
- **THEN** el sistema responde `400 Bad Request` con una respuesta de error clara

### Requirement: Decodificar foto Base64
El sistema SHALL aceptar una foto Base64 pura o con prefijo data URL, limpiar el prefijo si existe y rechazar contenido que no sea Base64 valido.

#### Scenario: Foto Base64 invalida
- **WHEN** el cliente envia `fotoBase64` con contenido que no puede decodificarse
- **THEN** el sistema responde `400 Bad Request` con codigo de error `FOTO_INVALIDA`

### Requirement: Guardar imagen en disco
El sistema SHALL guardar la imagen decodificada como archivo `.jpg` bajo la carpeta base configurable `app.fotos.base-path`.

#### Scenario: Imagen guardada fisicamente
- **WHEN** el request valido contiene una foto Base64 decodificable
- **THEN** el sistema escribe un archivo `.jpg` en el disco del servidor

### Requirement: Organizar imagenes por anio y mes
El sistema SHALL crear automaticamente carpetas por anio y mes usando el formato `yyyy/MM` dentro de la carpeta base de fotos.

#### Scenario: Carpeta mensual inexistente
- **WHEN** se registra una asistencia para una fecha cuyo directorio `yyyy/MM` no existe
- **THEN** el sistema crea el directorio antes de escribir la imagen

### Requirement: Guardar ruta relativa de foto
El sistema SHALL guardar en `ASISTENCIA.FOTO` solo la ruta relativa de la foto con formato `yyyy/MM/asistencia_{dni}_{fecha}_{hora-normalizada}_{idUbicacion}_{uuid}.jpg`.

#### Scenario: Persistencia sin ruta absoluta
- **WHEN** se guarda una asistencia correctamente
- **THEN** el campo `FOTO` no contiene la carpeta base absoluta y no contiene datos binarios de la imagen

### Requirement: Persistir en tabla ASISTENCIA existente
El sistema SHALL mapear y persistir registros en la tabla existente `ASISTENCIA` usando las columnas `ID_ASISTENCIA`, `DNI`, `FECHA`, `HORA`, `id_ubicacion` y `FOTO`.

#### Scenario: Registro en MariaDB
- **WHEN** el request valido se procesa correctamente
- **THEN** MariaDB contiene un nuevo registro en `ASISTENCIA` con los datos enviados y la ruta relativa de la foto

### Requirement: Externalizar configuracion de MariaDB
El sistema SHALL obtener URL, usuario y password de MariaDB desde configuracion externa y SHALL usar `spring.jpa.hibernate.ddl-auto=none`.

#### Scenario: Configuracion local de prueba
- **WHEN** se ejecuta la aplicacion en entorno local
- **THEN** la conexion se configura mediante propiedades o variables de entorno sin credenciales hardcodeadas en codigo Java

### Requirement: Manejar errores operativos
El sistema SHALL devolver `500 Internal Server Error` con respuesta clara cuando no pueda crear carpetas, escribir la imagen o persistir en MariaDB.

#### Scenario: Permisos insuficientes para fotos
- **WHEN** el usuario del proceso no tiene permisos para escribir en la carpeta base
- **THEN** el sistema responde con codigo de error `ERROR_AL_GUARDAR_FOTO` y mensaje claro

### Requirement: Documentar despliegue y permisos
El proyecto SHALL documentar configuracion de MariaDB, carpeta base de fotos, comandos sugeridos de permisos Linux y la migracion opcional de `ASISTENCIA.FOTO` a `varchar(255)`.

#### Scenario: Operador prepara el servidor
- **WHEN** un operador lee la documentacion del backend
- **THEN** encuentra los comandos para crear `/opt/reloj-asistencia/fotos`, ajustar permisos y configurar la conexion a MariaDB
