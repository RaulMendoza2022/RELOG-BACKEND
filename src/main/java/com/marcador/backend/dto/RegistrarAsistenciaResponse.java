package com.marcador.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record RegistrarAsistenciaResponse(
        Integer idAsistencia,
        Integer dni,
        String apellido,
        String nombre,
        LocalDate fecha,
        LocalTime hora,
        Integer idHorario,
        String foto,
        String mensaje
) {
}
