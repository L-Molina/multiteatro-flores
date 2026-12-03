package com.tpouade.multiteatro.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.tpouade.multiteatro.exception.SolicitudInvalidaException;

/**
 * Guarda las imagenes/afiches de las obras en disco.
 *
 * A diferencia de los comprobantes, las imagenes de obra son publicas: se
 * sirven desde /uploads/obras/** para que la cartelera pueda mostrarlas sin
 * token. El nombre fisico es un UUID para no exponer el nombre original.
 */
@Service
public class ImagenStorageService {

    private static final long MAX_BYTES = 2L * 1024 * 1024;
    private static final Set<String> EXTENSIONES = Set.of("jpg", "jpeg", "png", "webp", "svg");
    private static final Set<String> TIPOS = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/svg+xml");
    private static final Map<String, String> TIPO_POR_EXTENSION = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp",
            "svg", "image/svg+xml");

    private final Path baseDir;

    public ImagenStorageService(
            @Value("${app.uploads.obras-dir:uploads/obras}") String directorio) {
        this.baseDir = Paths.get(directorio).toAbsolutePath().normalize();
    }

    public ArchivoGuardado guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new SolicitudInvalidaException("Adjuntá la imagen de la obra.");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new SolicitudInvalidaException("La imagen no puede superar los 2 MB.");
        }

        String tipo = archivo.getContentType() == null
                ? null
                : archivo.getContentType().toLowerCase(Locale.ROOT).trim();
        if (tipo != null && !tipo.isEmpty() && !TIPOS.contains(tipo)) {
            throw new SolicitudInvalidaException("La imagen debe ser JPG, PNG, WEBP o SVG.");
        }

        String nombreOriginal = limpiarNombre(archivo.getOriginalFilename());
        String extension = extension(nombreOriginal, tipo);
        String nombreFisico = UUID.randomUUID() + "." + extension;

        try {
            Files.createDirectories(baseDir);
            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, baseDir.resolve(nombreFisico), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("No pudimos guardar la imagen de la obra.", ex);
        }

        return new ArchivoGuardado(nombreOriginal, nombreFisico);
    }

    public String tipoContenido(String nombreFisico) {
        if (nombreFisico == null) {
            return "application/octet-stream";
        }
        int punto = nombreFisico.lastIndexOf('.');
        if (punto < 0) {
            return "application/octet-stream";
        }
        String extension = nombreFisico.substring(punto + 1).toLowerCase(Locale.ROOT);
        return TIPO_POR_EXTENSION.getOrDefault(extension, "application/octet-stream");
    }

    private static String limpiarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.replace('\\', '/');
        int barra = limpio.lastIndexOf('/');
        if (barra >= 0) {
            limpio = limpio.substring(barra + 1);
        }
        limpio = limpio.replaceAll("[\\r\\n\\t]", " ").trim();
        if (limpio.isEmpty()) {
            limpio = "imagen";
        }
        return limpio.length() > 255 ? limpio.substring(limpio.length() - 255) : limpio;
    }

    private static String extension(String nombreOriginal, String tipo) {
        int punto = nombreOriginal.lastIndexOf('.');
        String extension = punto >= 0 && punto < nombreOriginal.length() - 1
                ? nombreOriginal.substring(punto + 1).toLowerCase(Locale.ROOT)
                : "";
        if (EXTENSIONES.contains(extension)) {
            return extension;
        }
        return switch (tipo == null ? "" : tipo) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/svg+xml" -> "svg";
            default -> throw new SolicitudInvalidaException(
                    "La imagen debe ser JPG, PNG, WEBP o SVG.");
        };
    }

    public record ArchivoGuardado(String nombreOriginal, String nombreFisico) {
    }
}
