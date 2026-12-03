package com.tpouade.multiteatro.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Expone las imagenes de obras subidas por el panel como archivos publicos.
 *
 * Las imagenes se guardan fuera de src/main/resources para no mezclar datos de
 * runtime con el codigo. La ruta /uploads/obras/** queda fuera de /api porque
 * un <img> de la cartelera no puede enviar el header Authorization.
 */
@Configuration
public class UploadsConfig implements WebMvcConfigurer {

    private final Path obrasDir;

    public UploadsConfig(
            @Value("${app.uploads.obras-dir:uploads/obras}") String directorio) {
        this.obrasDir = Paths.get(directorio).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = obrasDir.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/obras/**")
                .addResourceLocations(location);
    }
}
