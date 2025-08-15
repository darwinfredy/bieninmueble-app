package com.bieninmueble.app.service;

import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> findById(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario save(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public void deleteById(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public List<Usuario> findUsuariosActivos() {
        return usuarioRepository.findByActivoTrue();
    }

    public List<Usuario> findUsuariosInactivos() {
        return usuarioRepository.findByActivoFalse();
    }

    public Usuario activarUsuario(Long id, Usuario.TipoActivacion tipoActivacion, Integer meses) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(true);
            usuario.setTipoActivacion(tipoActivacion);
            usuario.setFechaActivacion(LocalDateTime.now());
            
            // Calcular fecha de vencimiento según el tipo
            switch (tipoActivacion) {
                case MESES:
                    if (meses != null && meses > 0) {
                        usuario.setMesesActivacion(meses);
                        usuario.setFechaVencimiento(LocalDateTime.now().plusMonths(meses));
                    }
                    break;
                case ANUAL:
                    usuario.setMesesActivacion(12);
                    usuario.setFechaVencimiento(LocalDateTime.now().plusYears(1));
                    break;
                case DIARIO:
                    if (meses != null && meses > 0) {
                        // Para tipo DIARIO, usar meses como días
                        usuario.setMesesActivacion(meses);
                        usuario.setFechaVencimiento(LocalDateTime.now().plusDays(meses));
                    } else {
                        // Por defecto 30 días si no se especifica
                        usuario.setMesesActivacion(30);
                        usuario.setFechaVencimiento(LocalDateTime.now().plusDays(30));
                    }
                    break;
                case SIN_ASIGNAR:
                    // Para tipo SIN_ASIGNAR, no establecer fecha de vencimiento
                    usuario.setMesesActivacion(null);
                    usuario.setFechaVencimiento(null);
                    // Mantener el usuario activo - el estado activo es independiente del tipo
                    break;
                case PENDIENTE:
                    // Para tipo PENDIENTE, no establecer fecha de vencimiento
                    usuario.setMesesActivacion(null);
                    usuario.setFechaVencimiento(null);
                    // Mantener el usuario activo - el estado activo es independiente del tipo
                    break;
                case INDEFINIDO:
                    usuario.setMesesActivacion(null);
                    usuario.setFechaVencimiento(null);
                    break;
            }
            
            return usuarioRepository.save(usuario);
        }
        return null;
    }

    public Usuario desactivarUsuario(Long id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(false);
            return usuarioRepository.save(usuario);
        }
        return null;
    }

    // Método simple para activar usuario sin cambiar tipo de activación
    public Usuario activarUsuarioSimple(Long id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(true);
            return usuarioRepository.save(usuario);
        }
        return null;
    }

    public List<Usuario> findUsuariosVencidos() {
        return usuarioRepository.findUsuariosVencidos(LocalDateTime.now());
    }

    public List<Usuario> findUsuariosPorVencer() {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime enUnaSemana = ahora.plusDays(7);
        return usuarioRepository.findUsuariosPorVencer(ahora, enUnaSemana);
    }

    // Métodos para estadísticas del dashboard
    public long contarUsuariosActivos() {
        return usuarioRepository.countByActivoTrue();
    }

    public long contarUsuariosInactivos() {
        return usuarioRepository.countByActivoFalse();
    }

    public long contarUsuariosRegistradosEsteMes() {
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        return usuarioRepository.countUsuariosRegistradosDesde(inicioMes);
    }

    public long contarTotalUsuarios() {
        return usuarioRepository.count();
    }
}
