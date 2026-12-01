package com.desarrolloweb.NegocioApp.dto.valoracionProducto;

public class ValoracionProductoResponseDTO {

    private Long id;
    private Long usuarioId;
    private Long productoId;
    private int estrellas;
    private String comentario;
    private String fecha;
    private String estadoModeracion;

    public ValoracionProductoResponseDTO(){

    }

    public ValoracionProductoResponseDTO(Long id, Long usuarioId, Long productoId, int estrellas, String comentario,
            String fecha) {
        this(id, usuarioId, productoId, estrellas, comentario, fecha, "APROBADA");
    }

    public ValoracionProductoResponseDTO(Long id, Long usuarioId, Long productoId, int estrellas, String comentario,
            String fecha, String estadoModeracion) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.productoId = productoId;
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

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public int getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(int estrellas) {
        this.estrellas = estrellas;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstadoModeracion() {
        return estadoModeracion;
    }

    public void setEstadoModeracion(String estadoModeracion) {
        this.estadoModeracion = estadoModeracion;
    }

}