package com.desarrolloweb.NegocioApp.productoTest;

import com.desarrolloweb.NegocioApp.service.ProductoImagenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoImagenServiceTest {
    private static final byte[] PNG_FIRMA = {
            (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a, 0x00
    };

    @TempDir
    Path directorioTemporal;

    @Test
    void creaCarpetaManifiestoYAgregaNuevasImagenes() throws Exception {
        ProductoImagenService servicio = new ProductoImagenService(directorioTemporal.toString());
        MockMultipartFile primera = new MockMultipartFile("imagenes", "frente.png", "image/png", PNG_FIRMA);
        MockMultipartFile segunda = new MockMultipartFile("imagenes", "lateral.png", "image/png", PNG_FIRMA);

        List<String> manifiestoUno = servicio.guardarImagenes(42L, List.of(primera));
        List<String> manifiestoDos = servicio.guardarImagenes(42L, List.of(segunda));

        Path carpeta = directorioTemporal.resolve("img/productos/42");
        String json = Files.readString(carpeta.resolve("imagenes.json"));
        assertEquals(1, manifiestoUno.size());
        assertEquals(2, manifiestoDos.size());
        assertTrue(json.contains(manifiestoUno.get(0)));
        assertTrue(json.contains(manifiestoDos.get(1)));
        assertTrue(Files.exists(carpeta.resolve(manifiestoUno.get(0))));
        assertTrue(Files.exists(carpeta.resolve(manifiestoDos.get(1))));
    }

    @Test
    void rechazaArchivosQueNoSonImagenesAdmitidas() {
        ProductoImagenService servicio = new ProductoImagenService(directorioTemporal.toString());
        MockMultipartFile archivoInvalido = new MockMultipartFile(
                "imagenes", "archivo.txt", "text/plain", new byte[]{1, 2, 3, 4});

        assertThrows(ResponseStatusException.class,
                () -> servicio.guardarImagenes(7L, List.of(archivoInvalido)));
    }

    @Test
    void permiteCambiarLaPortadaYEliminarImagenes() throws Exception {
        ProductoImagenService servicio = new ProductoImagenService(directorioTemporal.toString());
        MockMultipartFile primera = new MockMultipartFile("imagenes", "frente.png", "image/png", PNG_FIRMA);
        MockMultipartFile segunda = new MockMultipartFile("imagenes", "lateral.png", "image/png", PNG_FIRMA);

        List<String> iniciales = servicio.guardarImagenes(19L, List.of(primera, segunda));
        List<String> conNuevaPortada = servicio.establecerPortada(19L, iniciales.get(1));

        assertEquals(iniciales.get(1), conNuevaPortada.get(0));
        assertEquals(iniciales.get(0), conNuevaPortada.get(1));

        List<String> restantes = servicio.eliminarImagen(19L, iniciales.get(1));
        assertEquals(List.of(iniciales.get(0)), restantes);
        assertTrue(Files.exists(directorioTemporal.resolve("img/productos/19").resolve("imagenes.json")));
        assertTrue(Files.exists(directorioTemporal.resolve("img/productos/19").resolve(iniciales.get(0))));
        assertTrue(Files.notExists(directorioTemporal.resolve("img/productos/19").resolve(iniciales.get(1))));
    }

    @Test
    void noPermiteManipularArchivosFueraDeLaCarpetaDelProducto() {
        ProductoImagenService servicio = new ProductoImagenService(directorioTemporal.toString());

        assertThrows(ResponseStatusException.class, () -> servicio.eliminarImagen(5L, "../secreto.png"));
        assertThrows(ResponseStatusException.class, () -> servicio.establecerPortada(5L, "../secreto.png"));
    }
}
