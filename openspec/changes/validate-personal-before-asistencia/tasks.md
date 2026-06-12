## 1. OpenSpec

- [x] 1.1 Crear cambio `validate-personal-before-asistencia`.
- [x] 1.2 Documentar requisitos y escenarios de validacion contra `PERSONAL`.
- [x] 1.3 Validar el cambio OpenSpec.

## 2. Persistencia de PERSONAL

- [x] 2.1 Crear entidad `Personal` mapeada a `PERSONAL` con backticks.
- [x] 2.2 Crear `PersonalRepository`.

## 3. Registro de asistencia

- [x] 3.1 Modificar `AsistenciaService` para validar empleado antes de guardar foto.
- [x] 3.2 Agregar `apellido` y `nombre` a `RegistrarAsistenciaResponse`.
- [x] 3.3 Agregar excepciones `EmpleadoNoExisteException` y `EmpleadoInactivoException`.
- [x] 3.4 Agregar handlers especificos en `GlobalExceptionHandler`.

## 4. Verificacion

- [x] 4.1 Agregar o actualizar pruebas automatizadas del flujo exitoso.
- [x] 4.2 Probar que DNI inexistente responde `404 EMPLEADO_NO_EXISTE`.
- [x] 4.3 Probar que DNI inexistente no guarda foto ni asistencia.
- [x] 4.4 Probar que empleado inactivo responde `409 EMPLEADO_INACTIVO`.
- [x] 4.5 Ejecutar verificaciones del proyecto.
