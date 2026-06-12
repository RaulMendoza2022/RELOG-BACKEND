## MODIFIED Requirements

### Requirement: Registrar asistencia por API REST
El sistema SHALL exponer `POST /api/asistencias` con `Content-Type: application/json` para recibir `dni`, `fecha`, `hora`, `idHorario` y `fotoBase64`.

Por compatibilidad temporal, el backend MAY aceptar `idUbicacion` como alias JSON de `idHorario`, pero el nombre correcto del contrato es `idHorario`.

#### Scenario: Registro exitoso con idHorario
- **GIVEN** un request valido con `idHorario`
- **AND** el request contiene un DNI existente en `PERSONAL`
- **WHEN** el cliente invoca `POST /api/asistencias`
- **THEN** el sistema responde `201 Created` con `idAsistencia`, `dni`, `apellido`, `nombre`, `fecha`, `hora`, `idHorario`, `foto` y `mensaje`

### Requirement: Validar request de asistencia
El sistema SHALL validar que `dni`, `fecha`, `hora`, `idHorario` y `fotoBase64` sean obligatorios, que `dni` e `idHorario` sean positivos, y que `fotoBase64` no este vacio.

Por compatibilidad temporal, un request que envia `idUbicacion` SHALL satisfacer la validacion de `idHorario`.

#### Scenario: Request sin horario
- **GIVEN** un request sin `idHorario` ni `idUbicacion`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el sistema responde `400 Bad Request`

### Requirement: Guardar ruta relativa de foto
El sistema SHALL guardar en `ASISTENCIA.FOTO` solo la ruta relativa de la foto con formato `yyyy/MM/asistencia_{dni}_{fecha}_{hora-normalizada}_{idHorario}_{uuid}.jpg`.

#### Scenario: Persistencia sin ruta absoluta
- **WHEN** se guarda una asistencia correctamente
- **THEN** el campo `FOTO` no contiene la carpeta base absoluta y no contiene datos binarios de la imagen

### Requirement: Persistir en tabla ASISTENCIA existente
El sistema SHALL mapear y persistir registros en la tabla existente `ASISTENCIA` usando las columnas `ID_ASISTENCIA`, `DNI`, `FECHA`, `HORA`, `ID_HORARIO` y `FOTO`.

La tabla real no contiene `id_ubicacion`; el backend SHALL NOT crear ni modificar tablas y SHALL mantener `spring.jpa.hibernate.ddl-auto=none`.

#### Scenario: Registro en MariaDB con idHorario
- **GIVEN** un request con `idHorario`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el backend guarda el valor en `ASISTENCIA.ID_HORARIO`

#### Scenario: Compatibilidad con idUbicacion
- **GIVEN** un request antiguo con `idUbicacion`
- **WHEN** se invoca `POST /api/asistencias`
- **THEN** el backend lo acepta como alias de `idHorario`
- **AND** guarda el valor en `ASISTENCIA.ID_HORARIO`
