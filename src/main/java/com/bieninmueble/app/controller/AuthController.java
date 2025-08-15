package com.bieninmueble.app.controller;

import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginForm(@RequestParam(value = "error", required = false) String error,
                           @RequestParam(value = "logout", required = false) String logout,
                           Model model) {
        
        if (error != null) {
            model.addAttribute("error", "Credenciales incorrectas. Verifique su email y contraseña.");
        }
        
        if (logout != null) {
            model.addAttribute("mensaje", "Ha cerrado sesión exitosamente.");
        }
        
        model.addAttribute("titulo", "Mi Cuenta");
        model.addAttribute("usuario", new Usuario());
        return "auth/login";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute Usuario usuario,
                              BindingResult result,
                              @RequestParam String confirmPassword,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        
        // Validar que las contraseñas coincidan
        if (!usuario.getPassword().equals(confirmPassword)) {
            result.rejectValue("password", "error.usuario", "Las contraseñas no coinciden");
        }
        
        // Verificar si el email ya existe
        Optional<Usuario> usuarioExistente = usuarioService.findByEmail(usuario.getEmail());
        if (usuarioExistente.isPresent()) {
            result.rejectValue("email", "error.usuario", "Ya existe una cuenta con este email");
        }
        
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Mi Cuenta");
            model.addAttribute("error", "Por favor corrija los errores en el formulario");
            return "auth/login";
        }
        
        try {
            // Encriptar contraseña
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            
            // Configurar valores por defecto
            usuario.setRol(Usuario.Rol.USER);
            usuario.setActivo(true);
            usuario.setTipoActivacion(Usuario.TipoActivacion.INDEFINIDO);
            
            // Guardar usuario
            usuarioService.save(usuario);
            
            redirectAttributes.addFlashAttribute("mensaje", 
                "Cuenta creada exitosamente. Ya puede iniciar sesión.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            
            return "redirect:/auth/login";
            
        } catch (Exception e) {
            model.addAttribute("titulo", "Mi Cuenta");
            model.addAttribute("error", "Error al crear la cuenta: " + e.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm(Model model) {
        model.addAttribute("titulo", "Recuperar Contraseña");
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        
        Optional<Usuario> usuario = usuarioService.findByEmail(email);
        
        if (usuario.isPresent()) {
            // Aquí implementarías el envío de email para recuperación
            // Por ahora solo mostramos un mensaje
            redirectAttributes.addFlashAttribute("mensaje", 
                "Si el email existe en nuestro sistema, recibirá instrucciones para recuperar su contraseña.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "info");
        } else {
            redirectAttributes.addFlashAttribute("mensaje", 
                "Si el email existe en nuestro sistema, recibirá instrucciones para recuperar su contraseña.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "info");
        }
        
        return "redirect:/auth/login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, 
                        HttpServletResponse response,
                        RedirectAttributes redirectAttributes) {
        
        // Obtener la autenticación actual
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null) {
            // Realizar logout programático
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            
            // Agregar mensaje de confirmación
            redirectAttributes.addFlashAttribute("mensaje", 
                "Ha cerrado sesión exitosamente.");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        }
        
        // Redirigir a la página de login
        return "redirect:/auth/login";
    }
}
