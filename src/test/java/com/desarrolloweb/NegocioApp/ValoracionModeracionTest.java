package com.desarrolloweb.NegocioApp;

import com.desarrolloweb.NegocioApp.dto.valoracionNegocio.ValoracionNegocioRequestDTO;
import com.desarrolloweb.NegocioApp.dto.valoracionProducto.ValoracionProductoRequestDTO;
import com.desarrolloweb.NegocioApp.entity.Negocio;
import com.desarrolloweb.NegocioApp.entity.Producto;
import com.desarrolloweb.NegocioApp.entity.Usuario;
import com.desarrolloweb.NegocioApp.entity.ValoracionNegocio;
import com.desarrolloweb.NegocioApp.entity.ValoracionProducto;
import com.desarrolloweb.NegocioApp.exception.NotFoundException;
import com.desarrolloweb.NegocioApp.repository.NegocioRepository;
import com.desarrolloweb.NegocioApp.repository.ProductoRepository;
import com.desarrolloweb.NegocioApp.repository.UsuarioRepository;
import com.desarrolloweb.NegocioApp.repository.ValoracionNegocioRepository;
import com.desarrolloweb.NegocioApp.repository.ValoracionProductoRepository;
import com.desarrolloweb.NegocioApp.service.ValoracionNegocioService;
import com.desarrolloweb.NegocioApp.service.ValoracionProductoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValoracionModeracionTest {

    @Mock ValoracionNegocioRepository valoracionNegocioRepository;
    @Mock ValoracionProductoRepository valoracionProductoRepository;
    @Mock NegocioRepository negocioRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock ProductoRepository productoRepository;
    @InjectMocks ValoracionNegocioService negocioService;
    @InjectMocks ValoracionProductoService productoService;

    // ---------- Valoración de NEGOCIO ----------

    private ValoracionNegocio crearValoracionNegocio(String comentario) {
        Negocio negocio = new Negocio(); negocio.setId(5L);
        Usuario cliente = new Usuario(); cliente.setId(9L);
        when(negocioRepository.findById(5L)).thenReturn(Optional.of(negocio));
        when(usuarioRepository.findById(9L)).thenReturn(Optional.of(cliente));
        when(valoracionNegocioRepository.save(any(ValoracionNegocio.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        return negocioService.crear(new ValoracionNegocioRequestDTO(5L, 9L, 4, comentario), 9L);
    }

    @Test
    void negocioConComentarioQuedaPendiente() {
        assertEquals("PENDIENTE", crearValoracionNegocio("Muy buena atención").getEstadoModeracion());
    }

    @Test
    void negocioSinComentarioSePublicaDirecto() {
        assertEquals("APROBADA", crearValoracionNegocio(null).getEstadoModeracion());
    }

    @Test
    void negocioEditarComentarioVuelveAPendiente() {
        ValoracionNegocio existente = new ValoracionNegocio();
        existente.setEstrellas(5);
        existente.setComentario("Bien");
        existente.setEstadoModeracion("APROBADA");
        when(valoracionNegocioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(valoracionNegocioRepository.save(any(ValoracionNegocio.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ValoracionNegocioRequestDTO cambio = new ValoracionNegocioRequestDTO();
        cambio.setComentario("Texto nuevo");

        ValoracionNegocio res = negocioService.actualizar(1L, cambio).get();
        assertEquals("PENDIENTE", res.getEstadoModeracion());
    }

    @Test
    void negocioEditarSoloEstrellasNoCambiaElEstado() {
        ValoracionNegocio existente = new ValoracionNegocio();
        existente.setEstrellas(5);
        existente.setComentario("Bien");
        existente.setEstadoModeracion("APROBADA");
        when(valoracionNegocioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(valoracionNegocioRepository.save(any(ValoracionNegocio.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ValoracionNegocioRequestDTO cambio = new ValoracionNegocioRequestDTO();
        cambio.setEstrellas(3);

        ValoracionNegocio res = negocioService.actualizar(1L, cambio).get();
        assertEquals("APROBADA", res.getEstadoModeracion());
        assertEquals(3, res.getEstrellas());
    }

    @Test
    void negocioListaPublicaSoloPideLasAprobadas() {
        when(valoracionNegocioRepository.findByNegocioIdAndEstadoModeracion(5L, "APROBADA"))
                .thenReturn(List.of());
        negocioService.obtenerPorNegocio(5L);
        verify(valoracionNegocioRepository).findByNegocioIdAndEstadoModeracion(5L, "APROBADA");
        verify(valoracionNegocioRepository, never()).findByNegocioId(any());
    }

    @Test
    void negocioAdminPuedeAprobar() {
        ValoracionNegocio v = new ValoracionNegocio();
        v.setEstadoModeracion("PENDIENTE");
        when(valoracionNegocioRepository.findById(1L)).thenReturn(Optional.of(v));
        when(valoracionNegocioRepository.save(any(ValoracionNegocio.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        assertEquals("APROBADA", negocioService.moderar(1L, "APROBADA").getEstadoModeracion());
    }

    @Test
    void negocioModerarConEstadoInvalidoFalla() {
        assertThrows(IllegalArgumentException.class, () -> negocioService.moderar(1L, "PENDIENTE"));
        verify(valoracionNegocioRepository, never()).save(any());
    }

    @Test
    void negocioModerarInexistenteDaNotFound() {
        when(valoracionNegocioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> negocioService.moderar(99L, "RECHAZADA"));
    }

    // ---------- Valoración de PRODUCTO ----------

    private com.desarrolloweb.NegocioApp.dto.valoracionProducto.ValoracionProductoResponseDTO
            crearValoracionProducto(String comentario) {
        Usuario usuario = new Usuario(); usuario.setId(3L);
        Producto producto = new Producto(); producto.setId(7L);
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(7L)).thenReturn(Optional.of(producto));
        when(valoracionProductoRepository.save(any(ValoracionProducto.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        return productoService.crearValoracion(new ValoracionProductoRequestDTO(3L, 7L, 5, comentario));
    }

    @Test
    void productoConComentarioQuedaPendiente() {
        assertEquals("PENDIENTE", crearValoracionProducto("Excelente").getEstadoModeracion());
    }

    @Test
    void productoSinComentarioSePublicaDirecto() {
        assertEquals("APROBADA", crearValoracionProducto(null).getEstadoModeracion());
    }

    @Test
    void productoPromedioSoloCuentaLasAprobadas() {
        Usuario u = new Usuario(); u.setId(3L);
        Producto p = new Producto(); p.setId(7L);
        ValoracionProducto v1 = new ValoracionProducto(1L, u, p, 4, "a", LocalDateTime.now());
        ValoracionProducto v2 = new ValoracionProducto(2L, u, p, 2, "b", LocalDateTime.now());
        when(valoracionProductoRepository.findByProductoId_IdAndEstadoModeracion(7L, "APROBADA"))
                .thenReturn(List.of(v1, v2));

        var promedio = productoService.obtenerPromedio(7L);
        assertEquals(3.0, promedio.getPuntuacionPromedio(), 0.001);
        assertEquals(2, promedio.getTotalValoraciones());
        verify(valoracionProductoRepository, never()).findByProductoId_Id(any());
    }

    @Test
    void productoAdminPuedeRechazar() {
        Usuario u = new Usuario(); u.setId(3L);
        Producto p = new Producto(); p.setId(7L);
        ValoracionProducto v = new ValoracionProducto(1L, u, p, 4, "texto", LocalDateTime.now());
        v.setEstadoModeracion("PENDIENTE");
        when(valoracionProductoRepository.findById(1L)).thenReturn(Optional.of(v));
        when(valoracionProductoRepository.save(any(ValoracionProducto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertEquals("RECHAZADA", productoService.moderar(1L, "RECHAZADA").getEstadoModeracion());
    }

    @Test
    void productoListarConEstadoInvalidoFalla() {
        assertThrows(IllegalArgumentException.class, () -> productoService.listarPorEstado("BORRADA"));
    }
}