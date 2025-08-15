package com.bieninmueble.app.controller;

import com.bieninmueble.app.model.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @GetMapping
    public String showCheckout(Model model) {
        // Obtener usuario autenticado si existe
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() && 
            !authentication.getName().equals("anonymousUser")) {
            
            // Si el usuario está autenticado, obtener sus datos
            Object principal = authentication.getPrincipal();
            if (principal instanceof Usuario) {
                Usuario usuario = (Usuario) principal;
                model.addAttribute("usuario", usuario);
            }
        }
        
        model.addAttribute("titulo", "Finalizar Pedido - Membresía Platino");
        return "checkout";
    }

    @PostMapping("/process")
    public String processCheckout(@RequestParam String nombre,
                                 @RequestParam String apellido,
                                 @RequestParam String email,
                                 @RequestParam String telefono,
                                 @RequestParam String tipoDocumento,
                                 @RequestParam String numeroDocumento,
                                 @RequestParam String direccion,
                                 @RequestParam String ciudad,
                                 @RequestParam String departamento,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        
        try {
            // Validar datos requeridos
            if (nombre.trim().isEmpty() || apellido.trim().isEmpty() || 
                email.trim().isEmpty() || telefono.trim().isEmpty() ||
                tipoDocumento.trim().isEmpty() || numeroDocumento.trim().isEmpty() ||
                direccion.trim().isEmpty() || ciudad.trim().isEmpty() || 
                departamento.trim().isEmpty()) {
                
                redirectAttributes.addFlashAttribute("error", 
                    "Todos los campos son requeridos.");
                return "redirect:/checkout";
            }
            
            // Preparar datos para PayU
            model.addAttribute("nombre", nombre);
            model.addAttribute("apellido", apellido);
            model.addAttribute("email", email);
            model.addAttribute("telefono", telefono);
            model.addAttribute("tipoDocumento", tipoDocumento);
            model.addAttribute("numeroDocumento", numeroDocumento);
            model.addAttribute("direccion", direccion);
            model.addAttribute("ciudad", ciudad);
            model.addAttribute("departamento", departamento);
            
            // Datos del producto
            model.addAttribute("producto", "Platino");
            model.addAttribute("descripcion", "365 días de acceso MEJOR OPCIÓN - 50% AHORRO");
            model.addAttribute("valor", 179900);
            model.addAttribute("subtotal", 179900);
            model.addAttribute("total", 179900);
            
            // Por ahora redirigir a una página de confirmación
            // Aquí se integrará con PayU en el futuro
            redirectAttributes.addFlashAttribute("mensaje", 
                "Datos procesados correctamente. Redirigiendo a PayU...");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            
            return "redirect:/checkout/confirmation";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al procesar el pedido: " + e.getMessage());
            return "redirect:/checkout";
        }
    }
    
    @GetMapping("/confirmation")
    public String showConfirmation(Model model) {
        model.addAttribute("titulo", "Confirmación de Pedido");
        return "checkout-confirmation";
    }
}
