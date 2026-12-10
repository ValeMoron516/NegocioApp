package com.desarrolloweb.NegocioApp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Publica los logos de los negocios guardados en disco (uploads/img/negocios). */
@Configuration
public class NegocioLogosWebConfig implements WebMvcConfigurer {
    private final Path directorioLogos;

    public NegocioLogosWebConfig(@Value("${app.storage.upload-dir:uploads}") String directorioCarga) {
        this.directorioLogos = Path.of(directorioCarga).toAbsolutePath().normalize()
                .resolve("img").resolve("negocios");
        try {
            Files.createDirectories(this.directorioLogos);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo crear el directorio de logos de negocios", ex);
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/negocios/**")
                .addResourceLocations(directorioLogos.toUri().toString())
                .setCachePeriod(0);
    }
}