package com.desarrolloweb.NegocioApp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.desarrolloweb.NegocioApp.dto.venta.VentaRequestDTO;
import com.desarrolloweb.NegocioApp.dto.venta.VentaResponseDTO;
import com.desarrolloweb.NegocioApp.dto.negocio.DatosTransferenciaNegocioDTO;
import com.desarrolloweb.NegocioApp.service.AccessGuard;
import com.desarrolloweb.NegocioApp.service.VentaService;
import com.desarrolloweb.NegocioApp.service.NegocioService;
import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/ventas")
public class VentaController {
    @Autowired
    private AccessGuard guard;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private NegocioService negocioService;

    @PostMapping
    public ResponseEntity<VentaResponseDTO> crear(@RequestBody VentaRequestDTO request) {
        guard.createsSale(request);

        VentaResponseDTO creada = ventaService.crear(request);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> buscarPorId(@PathVariable Long id) {
        guard.viewsSale(id);

        VentaResponseDTO venta = ventaService.buscarPorId(id);
        return new ResponseEntity<>(venta, HttpStatus.OK);
    }

    @GetMapping("/{id}/datos-transferencia")
    public ResponseEntity<DatosTransferenciaNegocioDTO> datosTransferencia(@PathVariable Long id) {
        guard.saleOwner(id);
        VentaResponseDTO venta = ventaService.buscarPorId(id);
        return ResponseEntity.ok(negocioService.datosTransferencia(venta.getNegocioId()));
    }

    @GetMapping("/usuario/{id}")
    public ResponseEntity<List<VentaResponseDTO>> buscarPorUsuario(@PathVariable Long id) {
        guard.selfOrAdmin(id);

        List<VentaResponseDTO> ventas = ventaService.buscarPorUsuario(id);
        return new ResponseEntity<>(ventas, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> listarTodas() {
            guard.adminOnly();

        List<VentaResponseDTO> ventas = ventaService.listarTodo();
        return new ResponseEntity<>(ventas, HttpStatus.OK);
    }
    @GetMapping("/buscar")
    public ResponseEntity<List<VentaResponseDTO>> buscarPorFechas(@RequestParam(name="fecha_desde") LocalDate fechaDesde, @RequestParam(name="fecha_hasta") LocalDate fechaHasta) {
            guard.adminOnly();

        List<VentaResponseDTO> ventas = ventaService.buscarPorFechas(fechaDesde, fechaHasta);
        return new ResponseEntity<>(ventas, HttpStatus.OK);
    }
    @GetMapping("/negocio/{id}/total")
    public ResponseEntity<Long> contarPorNegocio(@PathVariable Long id) {
            guard.ownsBusiness(id);

        Long total = ventaService.contarPorNegocio(id);
        return new ResponseEntity<>(total, HttpStatus.OK);
    }
    @PutMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> actualizar(@PathVariable Long id, @RequestBody VentaRequestDTO request) {
            guard.adminOnly();

        VentaResponseDTO actualizada = ventaService.actualizar(id, request);
        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
            guard.adminOnly();

        ventaService.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/mias")
    public ResponseEntity<List<VentaResponseDTO>> misCompras() {
        guard.customerOnly();
        return ResponseEntity.ok(ventaService.buscarPorUsuario(guard.uid()));
    }
    @GetMapping("/negocio/{id}")
    public ResponseEntity<List<VentaResponseDTO>> ventasDelNegocio(@PathVariable Long id) {
        guard.ownsBusiness(id);
        return ResponseEntity.ok(ventaService.listarPorNegocio(id));
    }

    public record CancelacionRequest(String motivo) {}

    @PatchMapping("/{id}/cancelar-cliente")
    public ResponseEntity<VentaResponseDTO> cancelarCliente(@PathVariable Long id, @RequestBody CancelacionRequest request) {
        guard.saleOwner(id);
        return ResponseEntity.ok(ventaService.cancelarPendiente(id, "CLIENTE", request.motivo()));
    }

    @PatchMapping("/{id}/confirmar-recepcion")
    public ResponseEntity<VentaResponseDTO> confirmarRecepcion(@PathVariable Long id) {
        guard.customerOnly();
        guard.saleOwner(id);
        return ResponseEntity.ok(ventaService.confirmarRecepcion(id));
    }

    @PatchMapping("/{id}/cancelar-comercio")
    public ResponseEntity<VentaResponseDTO> cancelarComercio(@PathVariable Long id, @RequestBody CancelacionRequest request) {
        guard.ownsSaleBusiness(id);
        return ResponseEntity.ok(ventaService.cancelarPendiente(id, "COMERCIANTE", request.motivo()));
    }

    public record CambioEstadoRequest(String estado, String numeroComprobante, String numeroEnvio) {}

    @PatchMapping("/{id}/estado")
    public ResponseEntity<VentaResponseDTO> cambiarEstado(
        @PathVariable Long id, @RequestBody CambioEstadoRequest request) {
        // Puede cambiarla solo el propietario del negocio o un administrador.
        guard.ownsSaleBusiness(id);
        if (request == null || request.estado() == null || request.estado().isBlank())
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado obligatorio");
        if ("CANCELADO".equalsIgnoreCase(request.estado().trim()))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Usa la cancelacion con motivo");
        if ("ENTREGADO".equalsIgnoreCase(request.estado().trim()))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "La entrega la confirma el cliente");
        return ResponseEntity.ok(ventaService.cambiarEstado(id, request.estado(), request.numeroComprobante(), request.numeroEnvio()));
    }

}