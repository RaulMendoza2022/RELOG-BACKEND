package com.marcador.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marcador.backend.dto.RegistrarAsistenciaRequest;
import com.marcador.backend.dto.RegistrarAsistenciaResponse;
import com.marcador.backend.service.AsistenciaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Base64;
import org.junit.jupiter.api.Test;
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
                .andExpect(jsonPath("$.foto").value("2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg"))
                .andExpect(jsonPath("$.mensaje").value("Asistencia registrada correctamente"));
    }

    @Test
    void respondeBadRequestCuandoFaltanDatos() throws Exception {
        String body = """
                {
                  "dni": -1,
                  "fecha": "2026-06-08",
                  "hora": "10:45:30",
                  "idUbicacion": 1,
                  "fotoBase64": ""
                }
                """;

        mockMvc.perform(post("/api/asistencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("DATOS_INVALIDOS"));
    }
}
