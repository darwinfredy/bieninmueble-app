package com.bieninmueble.app.controller;

import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Estadísticas para el dashboard
        long totalUsuarios = usuarioService.contarTotalUsuarios();
        long usuariosActivos = usuarioService.contarUsuariosActivos();
        long usuariosInactivos = usuarioService.contarUsuariosInactivos();
        long usuariosEsteMes = usuarioService.contarUsuariosRegistradosEsteMes();
        
        List<Usuario> usuariosVencidos = usuarioService.findUsuariosVencidos();
        List<Usuario> usuariosPorVencer = usuarioService.findUsuariosPorVencer();
        List<Usuario> todosUsuarios = usuarioService.findAll();

        model.addAttribute("titulo", "Dashboard de Usuarios");
        model.addAttribute("totalUsuarios", totalUsuarios);
        model.addAttribute("usuariosActivos", usuariosActivos);
        model.addAttribute("usuariosInactivos", usuariosInactivos);
        model.addAttribute("usuariosEsteMes", usuariosEsteMes);
        model.addAttribute("usuariosVencidos", usuariosVencidos);
        model.addAttribute("usuariosPorVencer", usuariosPorVencer);
        model.addAttribute("usuarios", todosUsuarios);
        model.addAttribute("tiposActivacion", Usuario.TipoActivacion.values());

        return "usuarios/dashboard";
    }

    @GetMapping("/nuevo")
    public String nuevoUsuario(Model model) {
        model.addAttribute("titulo", "Nuevo Usuario");
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("tiposActivacion", Usuario.TipoActivacion.values());
        return "usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute Usuario usuario, 
                               @RequestParam(required = false) Integer mesesActivacion,
                               @RequestParam(required = false) String password,
                               @RequestParam(required = false) String confirmPassword,
                               @RequestParam(required = false) String estadoMembresia,
                               @RequestParam(required = false) Boolean activo,
                               RedirectAttributes redirectAttributes) {
        try {
            // Validar contraseñas para nuevo usuario
            if (usuario.getId() == null) {
                if (password == null || password.trim().isEmpty()) {
                    redirectAttributes.addFlashAttribute("mensaje", "La contraseña es obligatoria para nuevos usuarios");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "error");
                    return "redirect:/usuarios/nuevo";
                }
                if (!password.equals(confirmPassword)) {
                    redirectAttributes.addFlashAttribute("mensaje", "Las contraseñas no coinciden");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "error");
                    return "redirect:/usuarios/nuevo";
                }
                // Encriptar contraseña para nuevo usuario
                usuario.setPassword(passwordEncoder.encode(password));
                usuario = usuarioService.save(usuario);
                usuarioService.activarUsuario(usuario.getId(), usuario.getTipoActivacion(), mesesActivacion);
            } else {
                // Para usuario existente, solo actualizar contraseña si se proporciona
                Usuario usuarioExistente = usuarioService.findById(usuario.getId()).orElse(null);
                if (usuarioExistente != null) {
                    if (password != null && !password.trim().isEmpty()) {
                        if (!password.equals(confirmPassword)) {
                            redirectAttributes.addFlashAttribute("mensaje", "Las contraseñas no coinciden");
                            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
                            return "redirect:/usuarios/editar/" + usuario.getId();
                        }
                        usuario.setPassword(passwordEncoder.encode(password));
                    } else {
                        // Mantener contraseña existente
                        usuario.setPassword(usuarioExistente.getPassword());
                    }
                    
                    // Actualizar estado de membresía si se proporciona
                    if (estadoMembresia != null && !estadoMembresia.trim().isEmpty()) {
                        try {
                            Usuario.EstadoMembresia nuevoEstado = Usuario.EstadoMembresia.valueOf(estadoMembresia.trim().toUpperCase());
                            usuario.setEstadoMembresia(nuevoEstado);
                        } catch (IllegalArgumentException e) {
                            redirectAttributes.addFlashAttribute("mensaje", "Estado de membresía inválido: " + estadoMembresia);
                            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
                            return "redirect:/usuarios/editar/" + usuario.getId();
                        }
                    }
                    
                    // Actualizar campo activo si se proporciona
                    if (activo != null) {
                        usuario.setActivo(activo);
                    }
                    
                    // Si se cambió el tipo de activación y se proporcionaron meses, reactivar
                    if (usuario.getTipoActivacion() != usuarioExistente.getTipoActivacion() && 
                        mesesActivacion != null && mesesActivacion > 0) {
                        usuarioService.save(usuario);
                        usuarioService.activarUsuario(usuario.getId(), usuario.getTipoActivacion(), mesesActivacion);
                    } else {
                        usuarioService.save(usuario);
                    }
                }
            }
            
            redirectAttributes.addFlashAttribute("mensaje", "Usuario guardado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al guardar el usuario: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/usuarios/dashboard";
    }

    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);
        if (usuarioOpt.isPresent()) {
            model.addAttribute("titulo", "Editar Usuario");
            model.addAttribute("usuario", usuarioOpt.get());
            model.addAttribute("tiposActivacion", Usuario.TipoActivacion.values());
            return "usuarios/formulario";
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            return "redirect:/usuarios/dashboard";
        }
    }

    @PostMapping("/activar/{id}")
    public String activarUsuario(@PathVariable Long id, 
                               @RequestParam Usuario.TipoActivacion tipoActivacion,
                               @RequestParam(required = false) Integer meses,
                               RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.activarUsuario(id, tipoActivacion, meses);
            if (usuario != null) {
                redirectAttributes.addFlashAttribute("mensaje", "Usuario activado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
                redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al activar usuario: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/usuarios/dashboard";
    }

    @PostMapping("/desactivar/{id}")
    public String desactivarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.desactivarUsuario(id);
            if (usuario != null) {
                redirectAttributes.addFlashAttribute("mensaje", "Usuario desactivado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
                redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al desactivar usuario: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/usuarios/dashboard";
    }

    @PostMapping("/activar-simple/{id}")
    public String activarUsuarioSimple(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.activarUsuarioSimple(id);
            if (usuario != null) {
                redirectAttributes.addFlashAttribute("mensaje", "Usuario activado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
                redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al activar usuario: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/usuarios/dashboard";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.deleteById(id);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar usuario: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/usuarios/dashboard";
    }
}
