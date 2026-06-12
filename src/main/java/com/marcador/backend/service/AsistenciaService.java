package com.marcador.backend.service;

import com.marcador.backend.dto.RegistrarAsistenciaRequest;
import com.marcador.backend.dto.RegistrarAsistenciaResponse;
import com.marcador.backend.entity.Asistencia;
import com.marcador.backend.entity.Personal;
import com.marcador.backend.exception.EmpleadoInactivoException;
import com.marcador.backend.exception.EmpleadoNoExisteException;
import com.marcador.backend.repository.AsistenciaRepository;
import com.marcador.backend.repository.PersonalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final PersonalRepository personalRepository;
    private final FotoStorageService fotoStorageService;

    public AsistenciaService(
            AsistenciaRepository asistenciaRepository,
            PersonalRepository personalRepository,
            FotoStorageService fotoStorageService
    ) {
        this.asistenciaRepository = asistenciaRepository;
        this.personalRepository = personalRepository;
        this.fotoStorageService = fotoStorageService;
    }

    @Transactional
    public RegistrarAsistenciaResponse registrarAsistencia(RegistrarAsistenciaRequest request) {
        Personal personal = personalRepository.findById(request.dni())
                .orElseThrow(() -> new EmpleadoNoExisteException(
                        "El DNI ingresado no corresponde a ningun empleado registrado. Verifique el numero e intente nuevamente."
                ));

        validarEmpleadoActivo(personal);

        String foto = fotoStorageService.guardarFoto(
                request.fotoBase64(),
                request.dni(),
                request.fecha(),
                request.hora(),
                request.idHorario()
        );

        Asistencia asistencia = new Asistencia();
        asistencia.setDni(request.dni());
        asistencia.setFecha(request.fecha());
        asistencia.setHora(request.hora());
        asistencia.setIdHorario(request.idHorario());
        asistencia.setFoto(foto);

        Asistencia guardada = asistenciaRepository.save(asistencia);
        return new RegistrarAsistenciaResponse(
                guardada.getIdAsistencia(),
                guardada.getDni(),
                personal.getApellido(),
                personal.getNombre(),
                guardada.getFecha(),
                guardada.getHora(),
                guardada.getIdHorario(),
                guardada.getFoto(),
                "Asistencia registrada correctamente"
        );
    }

    private void validarEmpleadoActivo(Personal personal) {
        String estado = personal.getEstado();
        if (estado != null && !estado.trim().isEmpty() && !"A".equalsIgnoreCase(estado.trim())) {
            throw new EmpleadoInactivoException(
                    "El empleado se encuentra inactivo y no puede registrar asistencia."
            );
        }
    }
}
