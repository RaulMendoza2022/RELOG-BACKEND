## MODIFIED Requirements

### Requirement: Registrar asistencia por API REST
El sistema SHALL exponer `POST /api/asistencias` con `Content-Type: application/json` para recibir `dni`, `fecha`, `hora`, `idHorario` y `fotoBase64`.

#### Scenario: Registro exitoso
- **GIVEN** el request contiene un DNI existente en `PERSONAL`
- **WHEN** el cliente envia un request valido a `POST /api/asistencias`
- **THEN** el sistema responde `201 Created` con `idAsistencia`, `dni`, `apellido`, `nombre`, `fecha`, `hora`, `idHorario`, `foto` y `mensaje`

### Requirement: Guardar imagen en disco
El sistema SHALL guardar la imagen decodificada como archivo `.jpg` bajo la carpeta base configurable `app.fotos.base-path` solo despues de validar que el DNI exista en `PERSONAL`.

#### Scenario: Imagen guardada fisicamente
- **GIVEN** el request contiene un DNI existente en `PERSONAL`
- **WHEN** el request valido contiene una foto Base64 decodificable
- **THEN** el sistema escribe un archivo `.jpg` en el disco del servidor

#### Scenario: DNI inexistente no guarda imagen
- **GIVEN** el request contiene un DNI inexistente en `PERSONAL`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el sistema no escribe ningun archivo de foto en disco

## ADDED Requirements

### Requirement: Validar DNI contra PERSONAL antes de registrar asistencia
El sistema SHALL validar que el DNI exista en la tabla existente `PERSONAL` antes de guardar foto o insertar un registro en `ASISTENCIA`.

#### Scenario: DNI inexistente
- **GIVEN** un request con DNI inexistente en `PERSONAL`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el backend responde `404 Not Found` con codigo `EMPLEADO_NO_EXISTE`
- **AND** no inserta registro en `ASISTENCIA`
- **AND** no guarda foto en disco

### Requirement: Registrar asistencia solo para empleados existentes
El sistema SHALL continuar registrando asistencias para DNIs existentes en `PERSONAL` sin alterar el almacenamiento actual de fotos ni el mapeo de `ASISTENCIA`.

#### Scenario: DNI existente
- **GIVEN** un request con DNI existente en `PERSONAL`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el backend guarda la foto
- **AND** guarda la asistencia en `ASISTENCIA`
- **AND** responde `201 Created`

### Requirement: Incluir apellido y nombre en respuesta exitosa
El sistema SHALL incluir `apellido` y `nombre` del empleado en la respuesta exitosa de registro de asistencia.

#### Scenario: Respuesta con datos del empleado
- **GIVEN** un request valido con DNI existente en `PERSONAL`
- **WHEN** se registra la asistencia
- **THEN** la respuesta incluye `dni`, `apellido`, `nombre`, `fecha`, `hora`, `idHorario`, `foto` y `mensaje`

### Requirement: Mantener compatibilidad con guardado de fotos existente
El sistema SHALL mantener la carpeta base configurable, la creacion automatica de carpetas por anio y mes, y el formato de ruta relativa guardada en `ASISTENCIA.FOTO`.

#### Scenario: Compatibilidad de almacenamiento
- **GIVEN** el backend actual guarda fotos en `/opt/reloj-asistencia/fotos` por anio y mes
- **WHEN** se implementa la validacion contra `PERSONAL`
- **THEN** no se rompe la creacion automatica de carpetas
- **AND** no cambia el formato de ruta relativa guardada en `ASISTENCIA`

### Requirement: Validar empleado activo sin bloquear datos incompletos
El sistema SHALL rechazar empleados con `ESTADO` informado y distinto de `A`, y SHALL permitir empleados con `ESTADO` nulo o vacio para evitar bloquear registros existentes con datos incompletos.

#### Scenario: Empleado inactivo
- **GIVEN** un DNI existente con `ESTADO` distinto de `A`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el backend responde `409 Conflict` con codigo `EMPLEADO_INACTIVO`
- **AND** no guarda foto
- **AND** no guarda asistencia

#### Scenario: Empleado con estado no informado
- **GIVEN** un DNI existente con `ESTADO` nulo o vacio
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el backend permite registrar la asistencia como empleado existente
