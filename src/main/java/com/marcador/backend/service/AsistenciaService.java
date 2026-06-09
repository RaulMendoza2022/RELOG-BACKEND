package com.marcador.backend.service;

import com.marcador.backend.dto.RegistrarAsistenciaRequest;
import com.marcador.backend.dto.RegistrarAsistenciaResponse;
import com.marcador.backend.entity.Asistencia;
import com.marcador.backend.repository.AsistenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final FotoStorageService fotoStorageService;

    public AsistenciaService(AsistenciaRepository asistenciaRepository, FotoStorageService fotoStorageService) {
        this.asistenciaRepository = asistenciaRepository;
        this.fotoStorageService = fotoStorageService;
    }

    @Transactional
    public RegistrarAsistenciaResponse registrarAsistencia(RegistrarAsistenciaRequest request) {
        String foto = fotoStorageService.guardarFoto(
                request.fotoBase64(),
                request.dni(),
                request.fecha(),
                request.hora(),
                request.idUbicacion()
        );

        Asistencia asistencia = new Asistencia();
        asistencia.setDni(request.dni());
        asistencia.setFecha(request.fecha());
        asistencia.setHora(request.hora());
        asistencia.setIdUbicacion(request.idUbicacion());
        asistencia.setFoto(foto);

        Asistencia guardada = asistenciaRepository.save(asistencia);
        return new RegistrarAsistenciaResponse(
                guardada.getIdAsistencia(),
                guardada.getDni(),
                guardada.getFecha(),
                guardada.getHora(),
                guardada.getIdUbicacion(),
                guardada.getFoto(),
                "Asistencia registrada correctamente"
        );
    }
}
