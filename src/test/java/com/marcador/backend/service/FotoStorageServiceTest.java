package com.marcador.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marcador.backend.exception.AsistenciaValidationException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FotoStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void guardaFotoEnCarpetaPorAnioYMesYDevuelveRutaRelativa() {
        FotoStorageService service = new FotoStorageService(tempDir.toString());
        String fotoBase64 = Base64.getEncoder().encodeToString("imagen".getBytes());

        String relativePath = service.guardarFoto(
                fotoBase64,
                30111222,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1
        );

        assertThat(relativePath)
                .startsWith("2026/06/asistencia_30111222_2026-06-08_10-45-30_1_")
                .endsWith(".jpg");
        assertThat(Files.exists(tempDir.resolve(relativePath))).isTrue();
    }

    @Test
    void limpiaPrefijoDataUrlAntesDeGuardar() {
        FotoStorageService service = new FotoStorageService(tempDir.toString());
        String fotoBase64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString("imagen".getBytes());

        String relativePath = service.guardarFoto(
                fotoBase64,
                30111222,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1
        );

        assertThat(Files.exists(tempDir.resolve(relativePath))).isTrue();
    }

    @Test
    void rechazaBase64Invalido() {
        FotoStorageService service = new FotoStorageService(tempDir.toString());

        assertThatThrownBy(() -> service.guardarFoto(
                "no-es-base64",
                30111222,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1
        ))
                .isInstanceOf(AsistenciaValidationException.class)
                .hasMessage("La foto enviada no tiene un formato Base64 valido");
    }

}
