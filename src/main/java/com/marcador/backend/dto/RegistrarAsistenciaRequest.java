package com.marcador.backend.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalTime;

public record RegistrarAsistenciaRequest(
        @NotNull(message = "El DNI es obligatorio")
        @Positive(message = "El DNI debe ser positivo")
        Integer dni,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull(message = "La hora es obligatoria")
        LocalTime hora,

        @JsonAlias("idUbicacion")
        @NotNull(message = "El horario es obligatorio")
        @Positive(message = "El horario debe ser positivo")
        Integer idHorario,

        @NotBlank(message = "La foto es obligatoria")
        String fotoBase64
) {
}
