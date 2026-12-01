package com.desarrolloweb.NegocioApp.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "valoraciones_producto")
public class ValoracionProducto {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADA = "APROBADA";
    public static final String RECHAZADA = "RECHAZADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario usuarioId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto productoId;

    @Column(nullable = false)
    private Integer estrellas;

    @Column(nullable = true, length = 500)
    private String comentario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(name = "estado_moderacion", nullable = false, length = 20,
            columnDefinition = "VARCHAR(20) NOT NULL DEFAULT 'APROBADA'")
    private String estadoModeracion = APROBADA;

    // 1. Constructor vacío obligatorio para JPA
    public ValoracionProducto() {}

    // 2. Constructor con todos los datos usando tus setters
    public ValoracionProducto(Long id, Usuario usuarioId, Producto productoId, Integer estrellas, String comentario, LocalDateTime fecha) {
        setId(id);
        setUsuarioId(usuarioId);
        setProductoId(productoId);
        setEstrellas(estrellas);
        setComentario(comentario);
        setFecha(fecha);
    }

    // Getters convencionales
    public Long getId() {
        return id; 
    }

    public Usuario getUsuarioId() { 
        return usuarioId; 
    }

    public Producto getProductoId() { 
        return productoId; 
    }

    public Integer getEstrellas() { 
        return estrellas; 
    }

    public String getComentario() { 
        return comentario; 
    }

    public LocalDateTime getFecha() { 
        return fecha; 
    }

    public String getEstadoModeracion() {
        return estadoModeracion;
    }

    // Setters que juegan con los Getters para controlar el flujo (sin usar 'this.')
    public void setId(Long nuevoId) {
        if (nuevoId != getId()) {
            id = nuevoId;
        }
    }

    public void setUsuarioId(Usuario nuevoUsuarioId) {
        if (nuevoUsuarioId != getUsuarioId()) {
            usuarioId = nuevoUsuarioId;
        }
    }

    public void setProductoId(Producto nuevoProductoId) {
        if (nuevoProductoId != getProductoId()) {
            productoId = nuevoProductoId;
        }
    }

    public void setEstrellas(Integer nuevaEstrellas) {
        if (nuevaEstrellas != null && !nuevaEstrellas.equals(getEstrellas())) {
            estrellas = nuevaEstrellas;
        }
    }

    public void setComentario(String nuevoComentario) {
        if (nuevoComentario != null && !nuevoComentario.equals(getComentario())) {
            comentario = nuevoComentario;
        }
    }

    public void setFecha(LocalDateTime nuevaFecha) {
        if (nuevaFecha != null && !nuevaFecha.equals(getFecha())) {
            fecha = nuevaFecha;
        }
    }

    public void setEstadoModeracion(String nuevoEstado) {
        if (nuevoEstado != null && !nuevoEstado.equals(getEstadoModeracion())) {
            estadoModeracion = nuevoEstado;
        }
    }
}