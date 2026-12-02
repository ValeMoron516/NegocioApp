package com.desarrolloweb.NegocioApp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Publica las imágenes guardadas en disco sin incluirlas dentro del frontend ni del JAR. */
@Configuration
public class ProductoImagenesWebConfig implements WebMvcConfigurer {
    private final Path directorioProductos;

    public ProductoImagenesWebConfig(@Value("${app.storage.upload-dir:uploads}") String directorioCarga) {
        this.directorioProductos = Path.of(directorioCarga).toAbsolutePath().normalize()
                .resolve("img").resolve("productos");
        try {
            Files.createDirectories(this.directorioProductos);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo crear el directorio de imágenes de productos", ex);
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/productos/**")
                .addResourceLocations(directorioProductos.toUri().toString())
                .setCachePeriod(0);
    }
}
