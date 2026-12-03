package com.desarrolloweb.NegocioApp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Almacena imágenes de productos fuera del classpath, en un directorio persistente. */
@Service
public class ProductoImagenService {
    private static final int MAX_IMAGENES_POR_PRODUCTO = 10;
    private static final long MAX_BYTES_POR_IMAGEN = 8L * 1024 * 1024;
    private static final long MAX_BYTES_POR_CARGA = 30L * 1024 * 1024;
    private static final Pattern NOMBRE_SEGURO = Pattern.compile("[a-zA-Z0-9._-]+\\.(jpg|jpeg|png|webp)");
    private static final Pattern VALOR_JSON = Pattern.compile("\"([^\"]+)\"");

    private final Path directorioProductos;

    public ProductoImagenService(@Value("${app.storage.upload-dir:uploads}") String directorioCarga) {
        this.directorioProductos = Path.of(directorioCarga)
                .toAbsolutePath().normalize().resolve("img").resolve("productos");
    }

    /** Recibe una tanda de fotos y devuelve la lista completa del manifiesto. */
    public synchronized List<String> guardarImagenes(Long productoId, List<MultipartFile> imagenes) {
        if (productoId == null || productoId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de producto inválido");
        }
        if (imagenes == null || imagenes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccioná al menos una imagen");
        }

        // Se validan todos los archivos antes de escribir para evitar tandas parcialmente inválidas.
        List<ImagenValidada> validadas = imagenes.stream().map(this::validar).toList();
        long bytesTotales = validadas.stream().mapToLong(imagen -> imagen.bytes().length).sum();
        if (bytesTotales > MAX_BYTES_POR_CARGA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La carga completa no puede superar los 30 MB");
        }
        Path carpeta = directorioProductos.resolve(productoId.toString()).normalize();
        if (!carpeta.startsWith(directorioProductos)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ruta de producto inválida");
        }

        try {
            Files.createDirectories(carpeta);
            Path manifiesto = carpeta.resolve("imagenes.json");
            List<String> nombres = leerManifiesto(manifiesto);
            if (nombres.size() + validadas.size() > MAX_IMAGENES_POR_PRODUCTO) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cada producto puede tener como máximo " + MAX_IMAGENES_POR_PRODUCTO + " imágenes");
            }

            List<Path> archivosNuevos = new ArrayList<>();
            try {
                for (ImagenValidada imagen : validadas) {
                    String nombre = UUID.randomUUID() + "." + imagen.extension();
                    Path destino = carpeta.resolve(nombre).normalize();
                    Files.write(destino, imagen.bytes());
                    archivosNuevos.add(destino);
                    nombres.add(nombre);
                }
                escribirManifiestoAtomico(manifiesto, nombres);
                return List.copyOf(nombres);
            } catch (IOException | RuntimeException ex) {
                for (Path archivo : archivosNuevos) Files.deleteIfExists(archivo);
                throw ex;
            }
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudieron guardar las imágenes del producto", ex);
        }
    }

    /** Elimina una fotografía y la quita del manifiesto del producto. */
    public synchronized List<String> eliminarImagen(Long productoId, String nombre) {
        Path carpeta = carpetaProducto(productoId);
        validarNombreExistente(nombre);
        Path manifiesto = carpeta.resolve("imagenes.json");

        try {
            List<String> nombres = leerManifiesto(manifiesto);
            if (!nombres.contains(nombre)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La imagen indicada no existe en este producto");
            }

            List<String> actualizados = new ArrayList<>(nombres);
            actualizados.remove(nombre);
            Path archivo = carpeta.resolve(nombre).normalize();
            Path respaldo = carpeta.resolve(".eliminando-" + UUID.randomUUID() + ".tmp");
            boolean archivoMovido = false;

            try {
                if (Files.exists(archivo)) {
                    Files.move(archivo, respaldo, StandardCopyOption.REPLACE_EXISTING);
                    archivoMovido = true;
                }
                escribirManifiestoAtomico(manifiesto, actualizados);
            } catch (IOException | RuntimeException ex) {
                if (archivoMovido) Files.move(respaldo, archivo, StandardCopyOption.REPLACE_EXISTING);
                throw ex;
            }

            Files.deleteIfExists(respaldo);
            return List.copyOf(actualizados);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar la imagen del producto", ex);
        }
    }

    /** Mueve una imagen al primer lugar del manifiesto; la primera siempre es la portada. */
    public synchronized List<String> establecerPortada(Long productoId, String nombre) {
        Path carpeta = carpetaProducto(productoId);
        validarNombreExistente(nombre);

        try {
            Path manifiesto = carpeta.resolve("imagenes.json");
            List<String> nombres = leerManifiesto(manifiesto);
            if (!nombres.contains(nombre) || !Files.isRegularFile(carpeta.resolve(nombre))) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La imagen indicada no existe en este producto");
            }

            List<String> actualizados = new ArrayList<>(nombres);
            actualizados.remove(nombre);
            actualizados.add(0, nombre);
            escribirManifiestoAtomico(manifiesto, actualizados);
            return List.copyOf(actualizados);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo actualizar la portada del producto", ex);
        }
    }

    private Path carpetaProducto(Long productoId) {
        if (productoId == null || productoId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de producto inválido");
        }
        Path carpeta = directorioProductos.resolve(productoId.toString()).normalize();
        if (!carpeta.startsWith(directorioProductos)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ruta de producto inválida");
        }
        return carpeta;
    }

    private void validarNombreExistente(String nombre) {
        if (nombre == null || !NOMBRE_SEGURO.matcher(nombre).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de imagen inválido");
        }
    }

    private ImagenValidada validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se admiten archivos vacíos");
        }
        if (archivo.getSize() > MAX_BYTES_POR_IMAGEN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada imagen puede pesar como máximo 8 MB");
        }
        try {
            byte[] bytes = archivo.getBytes();
            String extension = detectarExtension(bytes);
            if (extension == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Formato no admitido. Usá JPG, PNG o WebP");
            }
            return new ImagenValidada(bytes, extension);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer una de las imágenes", ex);
        }
    }

    /** Verifica la firma binaria; no confía solamente en el nombre o MIME enviado por el navegador. */
    private String detectarExtension(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8 && (b[2] & 0xff) == 0xff) return "jpg";
        if (b.length >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 0x50 && b[2] == 0x4e
                && b[3] == 0x47 && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a) return "png";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "webp";
        return null;
    }

    private List<String> leerManifiesto(Path manifiesto) throws IOException {
        if (!Files.exists(manifiesto)) return new ArrayList<>();
        String contenido = Files.readString(manifiesto);
        String expresion = "\\s*\\[\\s*(?:\"[a-zA-Z0-9._-]+\\.(?:jpg|jpeg|png|webp)\"\\s*(?:,\\s*\"[a-zA-Z0-9._-]+\\.(?:jpg|jpeg|png|webp)\"\\s*)*)?\\]\\s*";
        if (!contenido.matches(expresion)) {
            throw new IOException("El archivo imagenes.json no contiene una lista válida de nombres de imágenes");
        }
        List<String> nombres = new ArrayList<>();
        Matcher matcher = VALOR_JSON.matcher(contenido);
        while (matcher.find()) {
            String nombre = matcher.group(1);
            if (NOMBRE_SEGURO.matcher(nombre).matches()) nombres.add(nombre);
        }
        return nombres;
    }

    private void escribirManifiestoAtomico(Path manifiesto, List<String> nombres) throws IOException {
        Path temporal = Files.createTempFile(manifiesto.getParent(), "imagenes-", ".tmp");
        try {
            StringBuilder json = new StringBuilder("[\n");
            for (int i = 0; i < nombres.size(); i++) {
                json.append("  \"").append(nombres.get(i)).append("\"");
                if (i + 1 < nombres.size()) json.append(',');
                json.append('\n');
            }
            json.append("]\n");
            Files.writeString(temporal, json.toString());
            try {
                Files.move(temporal, manifiesto, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, manifiesto, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private record ImagenValidada(byte[] bytes, String extension) {}
}
