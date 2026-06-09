package com.marcador.backend.service;

import com.marcador.backend.exception.AsistenciaValidationException;
import com.marcador.backend.exception.FotoStorageException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Base64;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class FotoStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FotoStorageService.class);

    @Value("${app.fotos.base-path}")
    private String fotosBasePath;

    public FotoStorageService(@Value("${app.fotos.base-path}") String fotosBasePath) {
        this.fotosBasePath = fotosBasePath;
    }

    public String guardarFoto(String fotoBase64, Integer dni, LocalDate fecha, LocalTime hora, Integer idUbicacion) {
        byte[] bytesImagen = decodificarBase64(fotoBase64);

        String anio = String.valueOf(fecha.getYear());
        String mes = String.format("%02d", fecha.getMonthValue());

        Path basePath = Paths.get(fotosBasePath);
        Path directorioDestino = basePath.resolve(anio).resolve(mes);

        try {
            LOGGER.info("Creando directorio para foto si no existe: {}", directorioDestino);
            Files.createDirectories(directorioDestino);
        } catch (IOException ex) {
            LOGGER.error("No se pudo crear el directorio para guardar la foto: {}", directorioDestino, ex);
            throw new FotoStorageException(
                    "ERROR_AL_GUARDAR_FOTO",
                    "No se pudo crear el directorio para guardar la foto: "
                            + directorioDestino
                            + ". Verifique permisos de escritura del usuario que ejecuta la aplicacion.",
                    ex
            );
        }

        String nombreArchivo = generarNombreArchivo(dni, fecha, hora, idUbicacion);
        Path rutaArchivo = directorioDestino.resolve(nombreArchivo);

        try {
            LOGGER.info("Guardando foto en: {}", rutaArchivo);
            Files.write(rutaArchivo, bytesImagen);
        } catch (IOException ex) {
            LOGGER.error("No se pudo guardar la foto en: {}", rutaArchivo, ex);
            throw new FotoStorageException(
                    "ERROR_AL_GUARDAR_FOTO",
                    "No se pudo guardar la foto en: "
                            + rutaArchivo
                            + ". Verifique permisos de escritura del usuario que ejecuta la aplicacion.",
                    ex
            );
        }

        return anio + "/" + mes + "/" + nombreArchivo;
    }

    private byte[] decodificarBase64(String fotoBase64) {
        String limpio = limpiarPrefijoDataUrl(fotoBase64);
        try {
            return Base64.getDecoder().decode(limpio);
        } catch (IllegalArgumentException ex) {
            throw new AsistenciaValidationException(
                    "FOTO_INVALIDA",
                    "La foto enviada no tiene un formato Base64 valido"
            );
        }
    }

    private String limpiarPrefijoDataUrl(String fotoBase64) {
        if (!StringUtils.hasText(fotoBase64)) {
            throw new AsistenciaValidationException("FOTO_INVALIDA", "La foto enviada esta vacia");
        }

        String trimmed = fotoBase64.trim();
        int commaIndex = trimmed.indexOf(',');
        if (trimmed.startsWith("data:") && commaIndex >= 0) {
            return trimmed.substring(commaIndex + 1).trim();
        }
        return trimmed;
    }

    private String generarNombreArchivo(Integer dni, LocalDate fecha, LocalTime hora, Integer idUbicacion) {
        String horaArchivo = hora.toString().replace(":", "-");
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return "asistencia_%d_%s_%s_%d_%s.jpg".formatted(
                dni,
                fecha,
                horaArchivo,
                idUbicacion,
                uuid
        );
    }
}
