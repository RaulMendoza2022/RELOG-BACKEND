## Why

La tabla real `ASISTENCIA` de la base `HOSPITAL` no tiene la columna `id_ubicacion`. La columna existente para el dato enviado por el reloj es `ID_HORARIO`, por lo que el backend no debe intentar insertar en `id_ubicacion`.

## What Changes

- Reemplazar el uso interno de `idUbicacion/id_ubicacion` por `idHorario/ID_HORARIO`.
- Aceptar `idUbicacion` temporalmente como alias JSON de `idHorario` para compatibilidad con clientes existentes.
- Devolver `idHorario` en la respuesta exitosa.
- Mantener el flujo actual de validacion contra `PERSONAL`, guardado de foto en disco, ruta relativa en `ASISTENCIA.FOTO` y `ddl-auto=none`.

## Impact

- Afecta `asistencia-rest-api`.
- No modifica la estructura de la base de datos.
- No cambia la carpeta base ni la organizacion `yyyy/MM` de fotos.
