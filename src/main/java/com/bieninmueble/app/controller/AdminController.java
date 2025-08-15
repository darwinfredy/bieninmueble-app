package com.bieninmueble.app.controller;

import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AdminController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/admin/setup")
    public String adminSetup(Model model) {
        // Verificar si ya existe un administrador
        Optional<Usuario> adminExistente = usuarioService.findByEmail("admin@bieninmueble.com");
        
        if (adminExistente.isPresent()) {
            model.addAttribute("adminExists", true);
            model.addAttribute("admin", adminExistente.get());
        } else {
            model.addAttribute("adminExists", false);
        }
        
        // Mostrar información del usuario actual
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && !auth.getName().equals("anonymousUser")) {
            Optional<Usuario> usuarioActual = usuarioService.findByEmail(auth.getName());
            if (usuarioActual.isPresent()) {
                model.addAttribute("usuarioActual", usuarioActual.get());
            }
        }
        
        model.addAttribute("titulo", "Configuración de Administrador");
        return "admin/setup";
    }

    @PostMapping("/admin/create")
    public String createAdmin(RedirectAttributes redirectAttributes) {
        try {
            // Verificar si ya existe
            Optional<Usuario> adminExistente = usuarioService.findByEmail("admin@bieninmueble.com");
            
            if (adminExistente.isPresent()) {
                redirectAttributes.addFlashAttribute("mensaje", "El usuario administrador ya existe");
                redirectAttributes.addFlashAttribute("tipoMensaje", "info");
            } else {
                // Crear usuario administrador
                Usuario admin = new Usuario();
                admin.setNombre("Administrador");
                admin.setApellido("Sistema");
                admin.setEmail("admin@bieninmueble.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setTelefono("3001234567");
                admin.setRol(Usuario.Rol.ADMIN);
                admin.setActivo(true);
                admin.setTipoActivacion(Usuario.TipoActivacion.INDEFINIDO);
                
                usuarioService.save(admin);
                
                redirectAttributes.addFlashAttribute("mensaje", "Usuario administrador creado exitosamente");
                redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al crear administrador: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/admin/setup";
    }

    @PostMapping("/admin/promote")
    public String promoteCurrentUser(RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && !auth.getName().equals("anonymousUser")) {
                Optional<Usuario> usuarioOpt = usuarioService.findByEmail(auth.getName());
                
                if (usuarioOpt.isPresent()) {
                    Usuario usuario = usuarioOpt.get();
                    usuario.setRol(Usuario.Rol.ADMIN);
                    usuarioService.save(usuario);
                    
                    redirectAttributes.addFlashAttribute("mensaje", "Usuario promovido a administrador exitosamente");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
                } else {
                    redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
                    redirectAttributes.addFlashAttribute("tipoMensaje", "error");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al promover usuario: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        }
        
        return "redirect:/admin/setup";
    }
}
