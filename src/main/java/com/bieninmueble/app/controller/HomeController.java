package com.bieninmueble.app.controller;
                    
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("titulo", "Bienes Inmuebles");
        model.addAttribute("mensaje", "Bienvenido a la aplicación de Bienes Inmuebles");
        return "home";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("titulo", "Acerca de");
        model.addAttribute("mensaje", "Esta es una aplicación de gestión de bienes inmuebles");
        return "about";
    }
}