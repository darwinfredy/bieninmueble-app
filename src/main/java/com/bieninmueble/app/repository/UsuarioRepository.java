package com.bieninmueble.app.repository;

import com.bieninmueble.app.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByEmail(String email);
    
    List<Usuario> findByActivoTrue();
    
    List<Usuario> findByActivoFalse();
    
    @Query("SELECT u FROM Usuario u WHERE u.fechaVencimiento < :fecha AND u.tipoActivacion != 'INDEFINIDO'")
    List<Usuario> findUsuariosVencidos(LocalDateTime fecha);
    
    @Query("SELECT u FROM Usuario u WHERE u.fechaVencimiento BETWEEN :fechaInicio AND :fechaFin")
    List<Usuario> findUsuariosPorVencer(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    long countByActivoTrue();
    
    long countByActivoFalse();
    
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.fechaRegistro >= :fechaInicio")
    long countUsuariosRegistradosDesde(LocalDateTime fechaInicio);
}
