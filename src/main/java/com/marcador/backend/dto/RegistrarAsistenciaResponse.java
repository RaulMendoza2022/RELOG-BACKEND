package com.marcador.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record RegistrarAsistenciaResponse(
        Integer idAsistencia,
        Integer dni,
        LocalDate fecha,
        LocalTime hora,
        Integer idUbicacion,
        String foto,
        String mensaje
) {
}
