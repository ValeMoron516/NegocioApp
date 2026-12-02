package com.desarrolloweb.NegocioApp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.desarrolloweb.NegocioApp.dto.valoracionProducto.ValoracionProductoRequestDTO;
import com.desarrolloweb.NegocioApp.dto.valoracionProducto.ValoracionProductoResponseDTO;
import com.desarrolloweb.NegocioApp.dto.valoracionProducto.ValoracionProductoPromedioDTO;
import com.desarrolloweb.NegocioApp.entity.Producto;
import com.desarrolloweb.NegocioApp.entity.Usuario;
import com.desarrolloweb.NegocioApp.entity.ValoracionProducto;
import com.desarrolloweb.NegocioApp.repository.ProductoRepository;
import com.desarrolloweb.NegocioApp.repository.UsuarioRepository;
import com.desarrolloweb.NegocioApp.repository.ValoracionProductoRepository;

@Service
public class ValoracionProductoService {
    private final ValoracionProductoRepository valoracionProductoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public ValoracionProductoService(ValoracionProductoRepository valoracionProductoRepository,
            UsuarioRepository usuarioRepository, ProductoRepository productoRepository) {
        this.valoracionProductoRepository = valoracionProductoRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public ValoracionProductoResponseDTO crearValoracion(ValoracionProductoRequestDTO dto) {
        if (dto == null || dto.getUsuarioId() == null || dto.getProductoId() == null) {
            throw new IllegalArgumentException("usuarioId y productoId son obligatorios");
        }
        if (dto.getEstrellas() < 1 || dto.getEstrellas() > 5) {
            throw new IllegalArgumentException("La puntuacion debe estar entre 1 y 5");
        }
        if (dto.getComentario() != null && dto.getComentario().length() > 500) {
            throw new IllegalArgumentException("El comentario supera los 500 caracteres");
        }
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado"));
        Producto producto = productoRepository.findById(dto.getProductoId())
                .orElseThrow(() -> new NoSuchElementException("Producto no encontrado"));

        ValoracionProducto valoracion = new ValoracionProducto();
        valoracion.setUsuarioId(usuario);
        valoracion.setProductoId(producto);
        valoracion.setEstrellas(dto.getEstrellas());
        valoracion.setComentario(dto.getComentario());
        valoracion.setFecha(LocalDateTime.now());
        // Comentario con texto -> espera al administrador. Solo estrellas -> se publica directo.
        valoracion.setEstadoModeracion(
                (dto.getComentario() != null && !dto.getComentario().isBlank())
                        ? ValoracionProducto.PENDIENTE
                        : ValoracionProducto.APROBADA);
        return convertir(valoracionProductoRepository.save(valoracion));
    }

    // Público: solo aprobadas
    @Transactional(readOnly = true)
    public List<ValoracionProductoResponseDTO> listarTodasLasValoraciones() {
        return valoracionProductoRepository.findByEstadoModeracion(ValoracionProducto.APROBADA)
                .stream().map(this::convertir).toList();
    }

    // Público: solo aprobadas
    @Transactional(readOnly = true)
    public List<ValoracionProductoResponseDTO> obtenerPorProducto(Long productoId) {
        return valoracionProductoRepository
                .findByProductoId_IdAndEstadoModeracion(productoId, ValoracionProducto.APROBADA)
                .stream().map(this::convertir).toList();
    }

    // El promedio solo cuenta las aprobadas
    @Transactional(readOnly = true)
    public ValoracionProductoPromedioDTO obtenerPromedio(Long productoId) {
        List<ValoracionProducto> lista = valoracionProductoRepository
                .findByProductoId_IdAndEstadoModeracion(productoId, ValoracionProducto.APROBADA);
        if (lista.isEmpty()) return new ValoracionProductoPromedioDTO(productoId, 0.0, 0);
        double promedio = lista.stream().mapToInt(ValoracionProducto::getEstrellas).average().orElse(0.0);
        return new ValoracionProductoPromedioDTO(productoId, promedio, lista.size());
    }

    @Transactional
    public void eliminarValoracion(Long id) {
        if (!valoracionProductoRepository.existsById(id)) {
            throw new NoSuchElementException("No existe una valoracion con el ID: " + id);
        }
        valoracionProductoRepository.deleteById(id);
    }

    // --- Moderación (administrador) ---
    @Transactional(readOnly = true)
    public List<ValoracionProductoResponseDTO> listarPorEstado(String estado) {
        if (!ValoracionProducto.PENDIENTE.equals(estado)
                && !ValoracionProducto.APROBADA.equals(estado)
                && !ValoracionProducto.RECHAZADA.equals(estado)) {
            throw new IllegalArgumentException("El estado debe ser PENDIENTE, APROBADA o RECHAZADA");
        }
        return valoracionProductoRepository.findByEstadoModeracionOrderByFechaDesc(estado)
                .stream().map(this::convertir).toList();
    }

    @Transactional
    public ValoracionProductoResponseDTO moderar(Long id, String nuevoEstado) {
        if (!ValoracionProducto.APROBADA.equals(nuevoEstado)
                && !ValoracionProducto.RECHAZADA.equals(nuevoEstado)) {
            throw new IllegalArgumentException("El estado debe ser APROBADA o RECHAZADA");
        }
        ValoracionProducto valoracion = valoracionProductoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe una valoracion con el ID: " + id));
        valoracion.setEstadoModeracion(nuevoEstado);
        return convertir(valoracionProductoRepository.save(valoracion));
    }

    @Transactional(readOnly = true)
    public List<ValoracionProductoResponseDTO> obtenerPorUsuario(Long usuarioId) {
        return valoracionProductoRepository.findByUsuarioId_Id(usuarioId)
                .stream().map(this::convertir).toList();
    }
    private ValoracionProductoResponseDTO convertir(ValoracionProducto valoracion) {
        return new ValoracionProductoResponseDTO(
                valoracion.getId(),
                valoracion.getUsuarioId() == null ? null : valoracion.getUsuarioId().getId(),
                valoracion.getProductoId() == null ? null : valoracion.getProductoId().getId(),
                valoracion.getEstrellas(), valoracion.getComentario(),
                valoracion.getFecha() == null ? null : valoracion.getFecha().toString(),
                valoracion.getEstadoModeracion());
    }
}