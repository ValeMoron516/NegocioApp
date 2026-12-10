package com.desarrolloweb.NegocioApp.service;

import com.desarrolloweb.NegocioApp.dto.negocio.NegocioRequestDTO;
import com.desarrolloweb.NegocioApp.dto.negocio.NegocioResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Guarda el logo de un negocio subido desde la computadora del dueño. */
@Service
public class NegocioLogoService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final NegocioService negocioService;
    private final Path directorioLogos;
    private final String prefijoPublico;

    public NegocioLogoService(NegocioService negocioService,
                              @Value("${app.storage.upload-dir:uploads}") String directorioCarga,
                              @Value("${server.servlet.context-path:}") String contextPath) {
        this.negocioService = negocioService;
        this.directorioLogos = Path.of(directorioCarga).toAbsolutePath().normalize()
                .resolve("img").resolve("negocios");
        // Ruta pública que se guarda en la base: /api/v1/img/negocios/<archivo>
        this.prefijoPublico = (contextPath == null ? "" : contextPath) + "/img/negocios/";
    }

    public NegocioResponseDTO guardarLogo(Long negocioId, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccioná una imagen");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El logo puede pesar como máximo 5 MB");
        }
        try {
            byte[] bytes = archivo.getBytes();
            String extension = detectarExtension(bytes);
            if (extension == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato no admitido. Usá JPG, PNG o WebP");
            }

            String anterior = negocioService.buscarPorId(negocioId).getImagenUrl();

            Files.createDirectories(directorioLogos);
            String nombre = UUID.randomUUID() + "." + extension;
            Path destino = directorioLogos.resolve(nombre).normalize();
            if (!destino.startsWith(directorioLogos)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ruta de logo inválida");
            }
            Files.write(destino, bytes);

            NegocioRequestDTO cambio = new NegocioRequestDTO();
            cambio.setImagenUrl(prefijoPublico + nombre);
            NegocioResponseDTO actualizado = negocioService.actualizar(negocioId, cambio);

            borrarAnterior(anterior);
            return actualizado;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el logo", ex);
        }
    }

    /** Solo borra archivos que esta misma función guardó; nunca una URL externa. */
    private void borrarAnterior(String imagenUrl) {
        if (imagenUrl == null || !imagenUrl.startsWith(prefijoPublico)) return;
        String nombre = imagenUrl.substring(prefijoPublico.length());
        if (!nombre.matches("[a-zA-Z0-9-]+\\.(jpg|png|webp)")) return;
        try {
            Files.deleteIfExists(directorioLogos.resolve(nombre));
        } catch (IOException ignorado) {
            // Un archivo viejo que no se pudo borrar no debe impedir el cambio de logo.
        }
    }

    /** Verifica la firma binaria; no confía solo en el nombre ni en el tipo que manda el navegador. */
    private String detectarExtension(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8 && (b[2] & 0xff) == 0xff) return "jpg";
        if (b.length >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 0x50 && b[2] == 0x4e
                && b[3] == 0x47 && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a) return "png";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "webp";
        return null;
    }
}