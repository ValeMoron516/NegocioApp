
package com.desarrolloweb.NegocioApp;

import com.desarrolloweb.NegocioApp.dto.venta.VentaRequestDTO;
import com.desarrolloweb.NegocioApp.dto.venta.VentaResponseDTO;
import com.desarrolloweb.NegocioApp.entity.*;
import com.desarrolloweb.NegocioApp.repository.*;
import com.desarrolloweb.NegocioApp.service.VentaService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private DireccionRepository direccionRepository;

    @Mock
    private NegocioRepository negocioRepository;

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaService ventaService;

    @Test
    void noPermiteComprarEnNegocioPropio() {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(3L);
        Direccion direccion = mock(Direccion.class);
        Negocio negocio = mock(Negocio.class);
        

        when(negocio.estaAprobado()).thenReturn(true);
        when(negocio.isHabilitado()).thenReturn(true);
        when(negocio.getUsuario()).thenReturn(usuario);


        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(1L))
                .thenReturn(Optional.of(direccion));
        when(negocioRepository.findById(1L))
                .thenReturn(Optional.of(negocio));

        VentaRequestDTO request = new VentaRequestDTO();
        request.setUsuarioId(3L);
        request.setDireccionId(1L);
        request.setNegocioId(1L);
        request.setProductos(List.of(
                new VentaRequestDTO.ProductoCompraDTO(1L, 1)
        ));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.crear(request)
        );

        assertTrue(error.getMessage().contains("propio negocio"));

        verify(ventaRepository, never()).save(any(Venta.class));
        verify(productoRepository, never()).buscarParaVenta(any());
    }
    @Test
    void crearVentaCalculaTotalYDescuentaStock() {

        Usuario usuario = mock(Usuario.class);
        Direccion direccion = mock(Direccion.class);
        Negocio negocio = mock(Negocio.class);

        when(usuario.getId()).thenReturn(3L);
        when(direccion.getId()).thenReturn(1L);
        when(direccion.getUsuarioId()).thenReturn(3L);
        when(negocio.getId()).thenReturn(1L);
        when(negocio.estaAprobado()).thenReturn(true);
        when(negocio.isHabilitado()).thenReturn(true);

        Producto producto = new Producto(
                1L,
                negocio,
                null,
                "Auriculares",
                "Auriculares Bluetooth",
                new BigDecimal("45000.00"),
                5
        , null);

        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(usuario));

        when(direccionRepository.findById(1L))
                .thenReturn(Optional.of(direccion));

        when(negocioRepository.findById(1L))
                .thenReturn(Optional.of(negocio));

        when(productoRepository.buscarParaVenta(1L))
                .thenReturn(Optional.of(producto));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocacion -> {
                    Venta venta = invocacion.getArgument(0);
                    venta.setId(99L);
                    return venta;
                });

        VentaRequestDTO request = new VentaRequestDTO();

        request.setUsuarioId(3L);
        request.setDireccionId(1L);
        request.setNegocioId(1L);
        request.setEstado("PENDIENTE");

        request.setProductos(List.of(
                new VentaRequestDTO.ProductoCompraDTO(1L, 2)
        ));

        VentaResponseDTO respuesta = ventaService.crear(request);

        // Dos auriculares de $45.000 = $90.000
        assertEquals(
                new BigDecimal("90000.00"),
                respuesta.getTotal()
        );

        // Stock original 5, se venden 2, quedan 3
        assertEquals(3, producto.getStock());

        // La respuesta debe incluir el producto comprado
        assertEquals(1, respuesta.getProductos().size());
        assertEquals(
                2,
                respuesta.getProductos().get(0).cantidad()
        );

        // Comprobar que se intentaron guardar los detalles
        verify(detalleVentaRepository).saveAll(any());
    }

@Test
void crearVentaSinStockDebeFallar() {

    Usuario usuario = mock(Usuario.class);
    Direccion direccion = mock(Direccion.class);
    Negocio negocio = mock(Negocio.class);

    when(negocio.getId()).thenReturn(1L);
        when(negocio.estaAprobado()).thenReturn(true);
        when(negocio.isHabilitado()).thenReturn(true);
    when(direccion.getUsuarioId()).thenReturn(3L);

    Producto producto = new Producto(
            1L,
            negocio,
            null,
            "Auriculares",
            "Auriculares Bluetooth",
            new BigDecimal("45000.00"),
            1
    , null);

    when(usuarioRepository.findById(3L))
            .thenReturn(Optional.of(usuario));

    when(direccionRepository.findById(1L))
            .thenReturn(Optional.of(direccion));

    when(negocioRepository.findById(1L))
            .thenReturn(Optional.of(negocio));

    when(productoRepository.buscarParaVenta(1L))
            .thenReturn(Optional.of(producto));

    VentaRequestDTO request = new VentaRequestDTO();

    request.setUsuarioId(3L);
    request.setDireccionId(1L);
    request.setNegocioId(1L);

    request.setProductos(List.of(
            new VentaRequestDTO.ProductoCompraDTO(1L, 2)
    ));

    Exception error = assertThrows(
            IllegalArgumentException.class,
            () -> ventaService.crear(request)
    );

    assertTrue(error.getMessage().contains("Stock insuficiente"));

    assertEquals(1, producto.getStock());

    verify(ventaRepository, never()).save(any(Venta.class));
    verify(detalleVentaRepository, never()).saveAll(any());
    verify(productoRepository, never()).save(any(Producto.class));
}


    @Test
    void totalNoPuedeCambiarseDesdePut() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado("PENDIENTE");
        venta.setTotal(new BigDecimal("45000.00"));
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        VentaRequestDTO request = new VentaRequestDTO();
        request.setTotal(new BigDecimal("1.00"));
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.actualizar(4L, request));
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void cancelarVentaReponeStockUnaSolaVez() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado("PENDIENTE");
        venta.setTotal(new BigDecimal("90000.00"));
        venta.setFechaVenta(java.time.LocalDateTime.now());
        Usuario usuario = new Usuario();
        usuario.setId(3L);
        Direccion direccion = new Direccion();
        direccion.setId(1L);
        Negocio negocio = new Negocio();
        negocio.setId(1L);
        venta.setUsuario(usuario);
        venta.setDireccion(direccion);
        venta.setNegocio(negocio);
        Producto producto = new Producto(1L, negocio, null, "Auriculares",
                "Bluetooth", new BigDecimal("45000.00"), 3, null);
        DetalleVenta detalle = new DetalleVenta(5L, venta, producto, 2,
                new BigDecimal("45000.00"));
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        when(detalleVentaRepository.findByVentaId(4L)).thenReturn(List.of(detalle));
        when(productoRepository.buscarParaVenta(1L)).thenReturn(Optional.of(producto));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(i -> i.getArgument(0));

        VentaRequestDTO request = new VentaRequestDTO();
        request.setEstado("CANCELADO");
        VentaResponseDTO respuesta = ventaService.actualizar(4L, request);
        assertEquals("CANCELADO", respuesta.getEstado());
        assertEquals(5, producto.getStock());
        assertEquals(new BigDecimal("90000.00"), respuesta.getTotal());
        verify(productoRepository, times(1)).save(producto);
    }


    @Test
    void actualizarVentaPendienteEnMinusculas() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado(" pendiente ");
        venta.setTotal(new BigDecimal("90000.00"));
        venta.setFechaVenta(java.time.LocalDateTime.now());
        Usuario u = new Usuario(); u.setId(3L);
        Direccion d = new Direccion(); d.setId(1L);
        Negocio n = new Negocio(); n.setId(1L);
        venta.setUsuario(u); venta.setDireccion(d); venta.setNegocio(n);
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(i -> i.getArgument(0));
        VentaRequestDTO request = new VentaRequestDTO();
        request.setEstado("pagado");
        request.setNumeroComprobante("12345678");
        VentaResponseDTO res = ventaService.actualizar(4L, request);
        assertEquals("PAGADO", res.getEstado());
        assertEquals("12345678", res.getNumeroComprobante());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void noPermiteMarcarPagadoSinComprobante() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado("PENDIENTE");
        venta.setTotal(new BigDecimal("100.00"));
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        VentaRequestDTO request = new VentaRequestDTO();
        request.setEstado("PAGADO");
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.actualizar(4L, request));
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void noPermiteMarcarEnviadoSinNumeroEnvio() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado("PAGADO");
        venta.setTotal(new BigDecimal("100.00"));
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        VentaRequestDTO request = new VentaRequestDTO();
        request.setEstado("ENVIADO");
        assertThrows(IllegalArgumentException.class,
                () -> ventaService.actualizar(4L, request));
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void cancelarVentaYaCanceladaEnMinusculasNoDuplicaStock() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado("cancelado");
        venta.setTotal(new BigDecimal("90000.00"));
        venta.setFechaVenta(java.time.LocalDateTime.now());
        Usuario u = new Usuario(); u.setId(3L);
        Direccion d = new Direccion(); d.setId(1L);
        Negocio n = new Negocio(); n.setId(1L);
        venta.setUsuario(u); venta.setDireccion(d); venta.setNegocio(n);
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(i -> i.getArgument(0));
        VentaRequestDTO request = new VentaRequestDTO();
        request.setEstado("CANCELADO");
        VentaResponseDTO res = ventaService.actualizar(4L, request);
        assertEquals("CANCELADO", res.getEstado());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void eliminarVentaPendienteMinusculaReponeStock() {
        Venta venta = new Venta();
        venta.setId(4L);
        venta.setEstado("pendiente");
        Negocio negocio = new Negocio(); negocio.setId(1L);
        Producto p = new Producto(5L, negocio, null, "Auriculares", "", new BigDecimal("10"), 3, null);
        DetalleVenta detalle = new DetalleVenta(6L, venta, p, 2, new BigDecimal("10"));
        when(ventaRepository.buscarParaModificar(4L)).thenReturn(Optional.of(venta));
        when(detalleVentaRepository.findByVentaId(4L)).thenReturn(List.of(detalle));
        when(productoRepository.buscarParaVenta(5L)).thenReturn(Optional.of(p));
        ventaService.eliminar(4L);
        assertEquals(5, p.getStock());
        verify(ventaRepository).delete(venta);
        verify(detalleVentaRepository).deleteAll(List.of(detalle));
    }


    @Test
    void noPermiteComprarEnComercioSuspendido() {
        Usuario usuario = mock(Usuario.class);
        Direccion direccion = mock(Direccion.class);
        Negocio negocio = new Negocio();

        negocio.setId(1L);
        negocio.setEstadoAprobacion("APROBADO");
        negocio.setHabilitado(false);

        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(usuario));

        when(direccionRepository.findById(1L))
                .thenReturn(Optional.of(direccion));

        when(negocioRepository.findById(1L))
                .thenReturn(Optional.of(negocio));

        VentaRequestDTO request = new VentaRequestDTO();
        request.setUsuarioId(3L);
        request.setDireccionId(1L);
        request.setNegocioId(1L);
        request.setProductos(List.of(
                new VentaRequestDTO.ProductoCompraDTO(1L, 1)
        ));

        var error = assertThrows(
            com.desarrolloweb.NegocioApp.exception.ConflictException.class,
            () -> ventaService.crear(request)
        );

        assertTrue(error.getMessage().contains("suspendido"));

        verify(ventaRepository, never()).save(any(Venta.class));
        verify(detalleVentaRepository, never()).saveAll(any());
        verifyNoInteractions(productoRepository);
    }
}
