package com.marcador.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marcador.backend.dto.RegistrarAsistenciaRequest;
import com.marcador.backend.dto.RegistrarAsistenciaResponse;
import com.marcador.backend.exception.EmpleadoInactivoException;
import com.marcador.backend.exception.EmpleadoNoExisteException;
import com.marcador.backend.service.AsistenciaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AsistenciaController.class)
class AsistenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AsistenciaService asistenciaService;

    @Test
    void respondeCreatedCuandoRegistraAsistencia() throws Exception {
        when(asistenciaService.registrarAsistencia(any())).thenReturn(new RegistrarAsistenciaResponse(
                15,
                30111222,
                "PEREZ",
                "JUAN CARLOS",
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1,
                "2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg",
                "Asistencia registrada correctamente"
        ));

        RegistrarAsistenciaRequest request = new RegistrarAsistenciaRequest(
                30111222,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1,
                Base64.getEncoder().encodeToString("imagen".getBytes())
        );

        mockMvc.perform(post("/api/asistencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAsistencia").value(15))
                .andExpect(jsonPath("$.dni").value(30111222))
                .andExpect(jsonPath("$.apellido").value("PEREZ"))
                .andExpect(jsonPath("$.nombre").value("JUAN CARLOS"))
                .andExpect(jsonPath("$.idHorario").value(1))
                .andExpect(jsonPath("$.foto").value("2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg"))
                .andExpect(jsonPath("$.mensaje").value("Asistencia registrada correctamente"));
    }

    @Test
    void respondeNotFoundCuandoEmpleadoNoExiste() throws Exception {
        when(asistenciaService.registrarAsistencia(any())).thenThrow(new EmpleadoNoExisteException(
                "El DNI ingresado no corresponde a ningun empleado registrado. Verifique el numero e intente nuevamente."
        ));

        RegistrarAsistenciaRequest request = new RegistrarAsistenciaRequest(
                99999999,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1,
                Base64.getEncoder().encodeToString("imagen".getBytes())
        );

        mockMvc.perform(post("/api/asistencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("EMPLEADO_NO_EXISTE"))
                .andExpect(jsonPath("$.mensaje").value(
                        "El DNI ingresado no corresponde a ningun empleado registrado. Verifique el numero e intente nuevamente."
                ));
    }

    @Test
    void respondeConflictCuandoEmpleadoInactivo() throws Exception {
        when(asistenciaService.registrarAsistencia(any())).thenThrow(new EmpleadoInactivoException(
                "El empleado se encuentra inactivo y no puede registrar asistencia."
        ));

        RegistrarAsistenciaRequest request = new RegistrarAsistenciaRequest(
                30111222,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1,
                Base64.getEncoder().encodeToString("imagen".getBytes())
        );

        mockMvc.perform(post("/api/asistencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("EMPLEADO_INACTIVO"))
                .andExpect(jsonPath("$.mensaje").value("El empleado se encuentra inactivo y no puede registrar asistencia."));
    }

    @Test
    void respondeBadRequestCuandoFaltanDatos() throws Exception {
        String body = """
                {
                  "dni": -1,
                  "fecha": "2026-06-08",
                  "hora": "10:45:30",
                  "fotoBase64": ""
                }
                """;

        mockMvc.perform(post("/api/asistencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("DATOS_INVALIDOS"));
    }

    @Test
    void aceptaIdUbicacionComoAliasTemporalDeIdHorario() throws Exception {
        when(asistenciaService.registrarAsistencia(any())).thenReturn(new RegistrarAsistenciaResponse(
                15,
                30111222,
                "PEREZ",
                "JUAN CARLOS",
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1,
                "2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg",
                "Asistencia registrada correctamente"
        ));

        String body = """
                {
                  "dni": 30111222,
                  "fecha": "2026-06-08",
                  "hora": "10:45:30",
                  "idUbicacion": 1,
                  "fotoBase64": "aG9sYQ=="
                }
                """;

        mockMvc.perform(post("/api/asistencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idHorario").value(1));

        ArgumentCaptor<RegistrarAsistenciaRequest> captor = ArgumentCaptor.forClass(RegistrarAsistenciaRequest.class);
        verify(asistenciaService).registrarAsistencia(captor.capture());
        org.assertj.core.api.Assertions.assertThat(captor.getValue().idHorario()).isEqualTo(1);
    }
}
