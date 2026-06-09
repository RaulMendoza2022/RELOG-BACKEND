package com.marcador.backend.controller;

import com.marcador.backend.dto.RegistrarAsistenciaRequest;
import com.marcador.backend.dto.RegistrarAsistenciaResponse;
import com.marcador.backend.service.AsistenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    public AsistenciaController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    @PostMapping
    public ResponseEntity<RegistrarAsistenciaResponse> registrar(
            @Valid @RequestBody RegistrarAsistenciaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(asistenciaService.registrarAsistencia(request));
    }
}
