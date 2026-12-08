package com.desarrolloweb.NegocioApp.dto.venta;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VentaResponseDTO {

    private Long id;
    private Long usuarioId;
    private Long direccionId;
    private Long negocioId;
    private LocalDate fechaVenta;
    private String estado;
    private String numeroComprobante;
    private String numeroEnvio;
    private BigDecimal total;

    private List<ProductoVendidoDto> productos = new ArrayList<>();

    public VentaResponseDTO() {
    }

    public VentaResponseDTO(Long id, Long usuarioId,
            Long direccionId, Long negocioId,
            LocalDate fechaVenta, String estado,
            BigDecimal total) {

        this.id = id;
        this.usuarioId = usuarioId;
        this.direccionId = direccionId;
        this.negocioId = negocioId;
        this.fechaVenta = fechaVenta;
        this.estado = estado;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getDireccionId() {
        return direccionId;
    }

    public void setDireccionId(Long direccionId) {
        this.direccionId = direccionId;
    }

    public Long getNegocioId() {
        return negocioId;
    }

    public void setNegocioId(Long negocioId) {
        this.negocioId = negocioId;
    }

    public LocalDate getFechaVenta() {
        return fechaVenta;
    }

    public void setFechaVenta(LocalDate fechaVenta) {
        this.fechaVenta = fechaVenta;
    }

    public String getNumeroComprobante() { return numeroComprobante; }
    public void setNumeroComprobante(String numeroComprobante) { this.numeroComprobante = numeroComprobante; }
    public String getNumeroEnvio() { return numeroEnvio; }
    public void setNumeroEnvio(String numeroEnvio) { this.numeroEnvio = numeroEnvio; }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<ProductoVendidoDto> getProductos() {
        return productos;
    }

    public void setProductos(List<ProductoVendidoDto> productos) {
        this.productos = productos;
    }

    public record ProductoVendidoDto(
            Long productoId,
            String nombre,
            Integer cantidad,
            BigDecimal precioUnitario) {
    }
    // Datos de entrega: los ve quien puede ver el pedido (cliente, dueño del negocio o admin).
    private String clienteNombre;
    private String clienteTelefono;
    private String direccionEntrega;
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String valor) { clienteNombre = valor; }
    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String valor) { clienteTelefono = valor; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String valor) { direccionEntrega = valor; }

    private String canceladoPor;
    private String motivoCancelacion;
    public String getCanceladoPor() { return canceladoPor; }
    public void setCanceladoPor(String valor) { canceladoPor = valor; }
    public String getMotivoCancelacion() { return motivoCancelacion; }
    public void setMotivoCancelacion(String valor) { motivoCancelacion = valor; }
}