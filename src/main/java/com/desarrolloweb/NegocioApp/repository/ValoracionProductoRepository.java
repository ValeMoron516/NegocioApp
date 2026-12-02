package com.desarrolloweb.NegocioApp.repository;


import com.desarrolloweb.NegocioApp.entity.ValoracionProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface ValoracionProductoRepository extends JpaRepository<ValoracionProducto, Long> {
    List<ValoracionProducto> findByProductoId_Id(Long productoId);
    boolean existsByProductoId_Id(Long productoId);

    // Consultas para lo que se muestra al público (solo un estado)
    List<ValoracionProducto> findByProductoId_IdAndEstadoModeracion(Long productoId, String estadoModeracion);

    List<ValoracionProducto> findByEstadoModeracion(String estadoModeracion);

    // Para la pantalla del administrador (las más nuevas primero)
    List<ValoracionProducto> findByEstadoModeracionOrderByFechaDesc(String estadoModeracion);
    java.util.List<ValoracionProducto> findByUsuarioId_Id(Long usuarioId);
}