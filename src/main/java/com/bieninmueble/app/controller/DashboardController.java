package com.bieninmueble.app.controller;

import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
public class DashboardController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Usuario usuario = usuarioService.findByEmail(email).orElse(null);
        
        if (usuario != null) {
            model.addAttribute("titulo", "Dashboard - " + usuario.getNombreCompleto());
            model.addAttribute("usuario", usuario);
            
            // Si es admin, mostrar estadísticas
            if (usuario.getRol() == Usuario.Rol.ADMIN) {
                long totalUsuarios = usuarioService.contarTotalUsuarios();
                long usuariosActivos = usuarioService.contarUsuariosActivos();
                long usuariosInactivos = usuarioService.contarUsuariosInactivos();
                
                model.addAttribute("totalUsuarios", totalUsuarios);
                model.addAttribute("usuariosActivos", usuariosActivos);
                model.addAttribute("usuariosInactivos", usuariosInactivos);
                model.addAttribute("esAdmin", true);
            } else {
                model.addAttribute("esAdmin", false);
            }
        } else {
            model.addAttribute("titulo", "Dashboard");
            model.addAttribute("esAdmin", false);
        }
        
        return "dashboard/main";
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Usuario usuario = usuarioService.findByEmail(email).orElse(null);
        
        if (usuario != null) {
            model.addAttribute("titulo", "Mi Perfil");
            model.addAttribute("usuario", usuario);
        }
        
        return "dashboard/perfil";
    }

    @PostMapping("/perfil/actualizar")
    public String actualizarPerfil(@Valid @ModelAttribute Usuario usuarioForm,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Usuario usuarioActual = usuarioService.findByEmail(email).orElse(null);
        
        if (usuarioActual == null) {
            redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            return "redirect:/perfil";
        }
        
        try {
            // Actualizar solo los campos permitidos
            usuarioActual.setNombre(usuarioForm.getNombre());
            usuarioActual.setApellido(usuarioForm.getApellido());
            usuarioActual.setTelefono(usuarioForm.getTelefono());
            
            usuarioService.save(usuarioActual);
            
            redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar perfil: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/perfil";
    }

    @PostMapping("/perfil/cambiar-password")
    public String cambiarPassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmNewPassword,
                                 RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Usuario usuario = usuarioService.findByEmail(email).orElse(null);
        
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            return "redirect:/perfil";
        }
        
        // Verificar contraseña actual
        if (!passwordEncoder.matches(currentPassword, usuario.getPassword())) {
            redirectAttributes.addFlashAttribute("mensaje", "La contraseña actual es incorrecta");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            return "redirect:/perfil";
        }
        
        // Verificar que las nuevas contraseñas coincidan
        if (!newPassword.equals(confirmNewPassword)) {
            redirectAttributes.addFlashAttribute("mensaje", "Las nuevas contraseñas no coinciden");
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
            return "redirect:/perfil";
        }
        
        try {
            // Actualizar contraseña
            usuario.setPassword(passwordEncoder.encode(newPassword));
            usuarioService.save(usuario);
            
            redirectAttributes.addFlashAttribute("mensaje", "Contraseña cambiada exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al cambiar contraseña: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/perfil";
    }

    @GetMapping("/membresias")
    public String membresias(Model model) {
        model.addAttribute("titulo", "Membresías - Bienes Inmuebles");
        return "membresias";
    }
}
