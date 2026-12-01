package com.desarrolloweb.NegocioApp.dto.valoracionNegocio;

import java.time.LocalDateTime;

public class ValoracionNegocioResponseDTO {

    private Long id;
    private Long negocioId;
    private Long clienteId;
    private Integer estrellas;
    private String comentario;
    private LocalDateTime fecha;
    private String estadoModeracion;

    public ValoracionNegocioResponseDTO() {
    }

    public ValoracionNegocioResponseDTO(Long id, Long negocioId, Long clienteId,
            Integer estrellas, String comentario, LocalDateTime fecha) {
        this(id, negocioId, clienteId, estrellas, comentario, fecha, "APROBADA");
    }

    public ValoracionNegocioResponseDTO(Long id, Long negocioId, Long clienteId,
            Integer estrellas, String comentario, LocalDateTime fecha, String estadoModeracion) {
        this.id = id;
        this.negocioId = negocioId;
        this.clienteId = clienteId;
        this.estrellas = estrellas;
        this.comentario = comentario;
        this.fecha = fecha;
        this.estadoModeracion = estadoModeracion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNegocioId() {
        return negocioId;
    }

    public void setNegocioId(Long negocioId) {
        this.negocioId = negocioId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Integer getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(Integer estrellas) {
        this.estrellas = estrellas;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getEstadoModeracion() {
        return estadoModeracion;
    }

    public void setEstadoModeracion(String estadoModeracion) {
        this.estadoModeracion = estadoModeracion;
    }
}