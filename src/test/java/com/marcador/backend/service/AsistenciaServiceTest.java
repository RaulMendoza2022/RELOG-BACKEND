package com.marcador.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.marcador.backend.dto.RegistrarAsistenciaRequest;
import com.marcador.backend.dto.RegistrarAsistenciaResponse;
import com.marcador.backend.entity.Asistencia;
import com.marcador.backend.entity.Personal;
import com.marcador.backend.exception.EmpleadoInactivoException;
import com.marcador.backend.exception.EmpleadoNoExisteException;
import com.marcador.backend.repository.AsistenciaRepository;
import com.marcador.backend.repository.PersonalRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsistenciaServiceTest {

    @Mock
    private AsistenciaRepository asistenciaRepository;

    @Mock
    private PersonalRepository personalRepository;

    @Mock
    private FotoStorageService fotoStorageService;

    @InjectMocks
    private AsistenciaService asistenciaService;

    @Test
    void registraAsistenciaParaEmpleadoExistenteYDevuelveNombreCompleto() {
        RegistrarAsistenciaRequest request = request(30111222);
        Personal personal = personal(30111222, "PEREZ", "JUAN CARLOS", "A");
        when(personalRepository.findById(30111222)).thenReturn(Optional.of(personal));
        when(fotoStorageService.guardarFoto(
                request.fotoBase64(),
                request.dni(),
                request.fecha(),
                request.hora(),
                request.idHorario()
        )).thenReturn("2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg");
        when(asistenciaRepository.save(org.mockito.ArgumentMatchers.any(Asistencia.class)))
                .thenAnswer(invocation -> {
                    Asistencia asistencia = invocation.getArgument(0);
                    asistencia.setIdAsistencia(15);
                    return asistencia;
                });

        RegistrarAsistenciaResponse response = asistenciaService.registrarAsistencia(request);

        assertThat(response.idAsistencia()).isEqualTo(15);
        assertThat(response.dni()).isEqualTo(30111222);
        assertThat(response.apellido()).isEqualTo("PEREZ");
        assertThat(response.nombre()).isEqualTo("JUAN CARLOS");
        assertThat(response.idHorario()).isEqualTo(1);
        assertThat(response.foto()).isEqualTo("2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg");

        ArgumentCaptor<Asistencia> captor = ArgumentCaptor.forClass(Asistencia.class);
        verify(asistenciaRepository).save(captor.capture());
        assertThat(captor.getValue().getDni()).isEqualTo(30111222);
        assertThat(captor.getValue().getIdHorario()).isEqualTo(1);
        assertThat(captor.getValue().getFoto()).isEqualTo(response.foto());
    }

    @Test
    void noGuardaFotoNiAsistenciaCuandoEmpleadoNoExiste() {
        RegistrarAsistenciaRequest request = request(99999999);
        when(personalRepository.findById(99999999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> asistenciaService.registrarAsistencia(request))
                .isInstanceOf(EmpleadoNoExisteException.class)
                .hasMessage("El DNI ingresado no corresponde a ningun empleado registrado. Verifique el numero e intente nuevamente.");

        verify(fotoStorageService, never()).guardarFoto(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        );
        verify(asistenciaRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void noGuardaFotoNiAsistenciaCuandoEmpleadoEstaInactivo() {
        RegistrarAsistenciaRequest request = request(30111222);
        when(personalRepository.findById(30111222)).thenReturn(Optional.of(personal(30111222, "PEREZ", "JUAN", "I")));

        assertThatThrownBy(() -> asistenciaService.registrarAsistencia(request))
                .isInstanceOf(EmpleadoInactivoException.class)
                .hasMessage("El empleado se encuentra inactivo y no puede registrar asistencia.");

        verify(fotoStorageService, never()).guardarFoto(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        );
        verify(asistenciaRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void permiteEmpleadoConEstadoVacioParaNoBloquearDatosExistentes() {
        RegistrarAsistenciaRequest request = request(30111222);
        Personal personal = personal(30111222, "PEREZ", "JUAN", " ");
        when(personalRepository.findById(30111222)).thenReturn(Optional.of(personal));
        when(fotoStorageService.guardarFoto(
                request.fotoBase64(),
                request.dni(),
                request.fecha(),
                request.hora(),
                request.idHorario()
        )).thenReturn("2026/06/asistencia_30111222_2026-06-08_10-45-30_1_a7f3c9.jpg");
        when(asistenciaRepository.save(org.mockito.ArgumentMatchers.any(Asistencia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegistrarAsistenciaResponse response = asistenciaService.registrarAsistencia(request);

        assertThat(response.dni()).isEqualTo(30111222);
        verify(asistenciaRepository).save(org.mockito.ArgumentMatchers.any(Asistencia.class));
    }

    private RegistrarAsistenciaRequest request(Integer dni) {
        return new RegistrarAsistenciaRequest(
                dni,
                LocalDate.of(2026, 6, 8),
                LocalTime.of(10, 45, 30),
                1,
                "aG9sYQ=="
        );
    }

    private Personal personal(Integer dni, String apellido, String nombre, String estado) {
        Personal personal = new Personal();
        personal.setDni(dni);
        personal.setApellido(apellido);
        personal.setNombre(nombre);
        personal.setEstado(estado);
        return personal;
    }
}
