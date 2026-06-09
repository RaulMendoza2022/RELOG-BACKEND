package com.marcador.backend.dto;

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

        @NotNull(message = "La ubicacion es obligatoria")
        @Positive(message = "La ubicacion debe ser positiva")
        Integer idUbicacion,

        @NotBlank(message = "La foto es obligatoria")
        String fotoBase64
) {
}
