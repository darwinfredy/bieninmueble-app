package com.bieninmueble.app.controller;

import com.bieninmueble.app.model.Inmueble;
import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.service.InmuebleService;
import com.bieninmueble.app.service.UsuarioService;
import com.bieninmueble.app.service.ExcelExportService;
import com.bieninmueble.app.service.PdfExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/inmuebles")
public class InmuebleController {

    private static final Logger logger = LoggerFactory.getLogger(InmuebleController.class);

    @Autowired
    private InmuebleService inmuebleService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private ExcelExportService excelExportService;
    
    @Autowired
    private PdfExportService pdfExportService;

    // Vista para listar inmuebles con paginación
    @GetMapping
    public String listarInmuebles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {
        logger.info("📊 Listando inmuebles - Página: {}, Tamaño: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Inmueble> inmueblePage = inmuebleService.obtenerTodosPaginado(pageable);
        
        model.addAttribute("inmueblePage", inmueblePage);
        model.addAttribute("inmuebles", inmueblePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", inmueblePage.getTotalPages());
        model.addAttribute("totalElements", inmueblePage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        
        return "inmuebles/lista";
    }

    // Vista para mostrar un inmueble específico
    @GetMapping("/{id}")
    public String mostrarInmueble(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.info("🔍 Buscando inmueble con ID: {}", id);
        
        Optional<Inmueble> inmueble = inmuebleService.obtenerPorId(id);
        if (inmueble.isPresent()) {
            logger.info("✅ Inmueble encontrado: {}", inmueble.get().getBieninmueble());
            model.addAttribute("inmueble", inmueble.get());
            return "inmuebles/detalle";
        }
        logger.warn("❌ Inmueble con ID {} no encontrado, redirigiendo a lista", id);
        redirectAttributes.addFlashAttribute("mensaje", "Inmueble no encontrado");
        redirectAttributes.addFlashAttribute("tipoMensaje", "error");
        return "redirect:/inmuebles";
    }

    // Vista para crear nuevo inmueble
    @GetMapping("/nuevo")
    public String nuevoInmueble(Model model) {
        logger.info("📝 Creando nuevo inmueble");
        model.addAttribute("inmueble", new Inmueble());
        return "inmuebles/formulario";
    }

    // Procesar creación de inmueble
    @PostMapping
    public String crearInmueble(@ModelAttribute Inmueble inmueble) {
        inmuebleService.guardar(inmueble);
        return "redirect:/inmuebles";
    }

    // Vista para editar inmueble
    @GetMapping("/{id}/editar")
    public String editarInmueble(@PathVariable Long id, Model model) {
        Optional<Inmueble> inmueble = inmuebleService.obtenerPorId(id);
        if (inmueble.isPresent()) {
            model.addAttribute("inmueble", inmueble.get());
            return "inmuebles/formulario";
        }
        return "redirect:/inmuebles";
    }

    // Procesar actualización de inmueble
    @PostMapping("/{id}")
    public String actualizarInmueble(@PathVariable Long id, @ModelAttribute Inmueble inmueble) {
        inmuebleService.actualizar(id, inmueble);
        return "redirect:/inmuebles";
    }

    // Eliminar inmueble
    @PostMapping("/{id}/eliminar")
    public String eliminarInmueble(@PathVariable Long id) {
        inmuebleService.eliminar(id);
        return "redirect:/inmuebles";
    }

    // API REST endpoints
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<Inmueble>> obtenerTodosAPI() {
        List<Inmueble> inmuebles = inmuebleService.obtenerTodos();
        return ResponseEntity.ok(inmuebles);
    }

    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Inmueble> obtenerPorIdAPI(@PathVariable Long id) {
        Optional<Inmueble> inmueble = inmuebleService.obtenerPorId(id);
        return inmueble.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<Inmueble> crearAPI(@RequestBody Inmueble inmueble) {
        Inmueble guardado = inmuebleService.guardar(inmueble);
        return ResponseEntity.ok(guardado);
    }

    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Inmueble> actualizarAPI(@PathVariable Long id, @RequestBody Inmueble inmueble) {
        Inmueble actualizado = inmuebleService.actualizar(id, inmueble);
        if (actualizado != null) {
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Void> eliminarAPI(@PathVariable Long id) {
        boolean eliminado = inmuebleService.eliminar(id);
        if (eliminado) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Búsqueda avanzada con paginación
    @GetMapping("/buscar")
    public String buscarConFiltros(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) String departamento,
            @RequestParam(required = false) BigDecimal avaluoMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {

        logger.info("🔍 Buscando inmuebles - Ciudad: {}, Departamento: {}, Avalúo Max: {}", ciudad, departamento, avaluoMax);
        
        // Convertir strings vacíos a null y limpiar espacios
        String ciudadBusqueda = (ciudad != null && !ciudad.trim().isEmpty()) ? ciudad.trim() : null;
        String departamentoBusqueda = (departamento != null && !departamento.trim().isEmpty()) ? departamento.trim() : null;

        // Configurar paginación y ordenamiento
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        List<Inmueble> inmuebles = inmuebleService.buscarConFiltros(ciudadBusqueda, departamentoBusqueda, avaluoMax);
        int start = page * size;
        int end = Math.min(start + size, inmuebles.size());
        List<Inmueble> inmueblesPaginados = start < inmuebles.size() ? inmuebles.subList(start, end) : List.of();
        
        int totalPages = (int) Math.ceil((double) inmuebles.size() / size);
        
        model.addAttribute("inmuebles", inmueblesPaginados);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", (long) inmuebles.size());
        model.addAttribute("size", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        
        model.addAttribute("titulo", "Resultados de la Búsqueda");
        model.addAttribute("filtroCiudad", ciudad);
        model.addAttribute("filtroDepartamento", departamento);
        model.addAttribute("filtroAvaluoMax", avaluoMax);
        
        model.addAttribute("inmueblePage", new org.springframework.data.domain.PageImpl<>(inmueblesPaginados, pageable, inmuebles.size()));
        
        return "inmuebles/lista";
    }

    // Vista para búsqueda por ID
    @GetMapping("/codigo")
    public String buscarPorCodigoForm(Model model) {
        logger.info("🔍 Mostrando formulario de búsqueda por ID");
        return "inmuebles/buscar-codigo";
    }

    // Procesar búsqueda por ID
    @PostMapping("/codigo")
    public String buscarPorCodigo(@RequestParam String codigo, Model model) {
        logger.info("🔍 Buscando inmueble con ID: {}", codigo);
        
        // Verificar que el usuario tenga suscripción activa
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Usuario usuario = usuarioService.findByEmail(email).orElse(null);
        
        if (usuario == null) {
            logger.warn("❌ Usuario no encontrado: {}", email);
            model.addAttribute("error", "Usuario no encontrado");
            return "inmuebles/buscar-codigo";
        }
        
        // Verificar estado de membresía
        Usuario.EstadoMembresia estadoActual = usuario.getEstadoMembresiaActual();
        if (estadoActual != Usuario.EstadoMembresia.ACTIVO) {
            logger.warn("❌ Usuario {} con membresía {} intentó buscar por código", email, estadoActual);
            String mensaje = switch (estadoActual) {
                case PENDIENTE -> "Tu cuenta está pendiente de activación. No puedes consultar detalles de inmuebles por código.";
                case INACTIVO -> "Tu cuenta está inactiva. Contacta al administrador para activarla.";
                case VENCIDO -> "Tu membresía ha vencido. Contacta al administrador para renovarla.";
                default -> "No tienes permisos para consultar detalles de inmuebles por código.";
            };
            model.addAttribute("error", mensaje);
            model.addAttribute("codigoBuscado", codigo);
            return "inmuebles/buscar-codigo";
        }
        
        if (codigo == null || codigo.trim().isEmpty()) {
            model.addAttribute("error", "Por favor ingrese un ID válido");
            return "inmuebles/buscar-codigo";
        }
        
        try {
            Long id = Long.parseLong(codigo.trim());
            Optional<Inmueble> inmueble = inmuebleService.obtenerPorId(id);
            
            if (inmueble.isPresent()) {
                logger.info("✅ Inmueble encontrado: {} - Usuario autorizado: {}", inmueble.get().getBieninmueble(), email);
                model.addAttribute("inmueble", inmueble.get());
                model.addAttribute("codigoBuscado", codigo);
            } else {
                logger.warn("❌ No se encontró inmueble con ID: {}", id);
                model.addAttribute("error", "No se encontró ningún inmueble con el ID: " + codigo);
                model.addAttribute("codigoBuscado", codigo);
            }
        } catch (NumberFormatException e) {
            logger.warn("❌ ID inválido: {}", codigo);
            model.addAttribute("error", "El ID debe ser un número válido");
            model.addAttribute("codigoBuscado", codigo);
        }
        
        return "inmuebles/buscar-codigo";
    }
    
    // Exportar a Excel
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportToExcel(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) String departamento,
            @RequestParam(required = false) BigDecimal avaluoMax) {
        
        try {
            List<Inmueble> inmuebles;
            
            // Aplicar filtros si existen
            if ((ciudad != null && !ciudad.trim().isEmpty()) || 
                (departamento != null && !departamento.trim().isEmpty()) || 
                avaluoMax != null) {
                
                String ciudadBusqueda = (ciudad != null && !ciudad.trim().isEmpty()) ? ciudad.trim() : null;
                String departamentoBusqueda = (departamento != null && !departamento.trim().isEmpty()) ? departamento.trim() : null;
                inmuebles = inmuebleService.buscarConFiltros(ciudadBusqueda, departamentoBusqueda, avaluoMax);
                logger.info("📊 Exportando {} inmuebles filtrados a Excel", inmuebles.size());
            } else {
                inmuebles = inmuebleService.obtenerTodos();
                logger.info("📊 Exportando {} inmuebles totales a Excel", inmuebles.size());
            }
            
            byte[] excelData = excelExportService.exportToExcel(inmuebles);
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "inmuebles_" + timestamp + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
                    
        } catch (IOException e) {
            logger.error("❌ Error al exportar a Excel: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Exportar a PDF
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportToPdf(
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) String departamento,
            @RequestParam(required = false) BigDecimal avaluoMax) {
        
        try {
            List<Inmueble> inmuebles;
            
            // Aplicar filtros si existen
            if ((ciudad != null && !ciudad.trim().isEmpty()) || 
                (departamento != null && !departamento.trim().isEmpty()) || 
                avaluoMax != null) {
                
                String ciudadBusqueda = (ciudad != null && !ciudad.trim().isEmpty()) ? ciudad.trim() : null;
                String departamentoBusqueda = (departamento != null && !departamento.trim().isEmpty()) ? departamento.trim() : null;
                inmuebles = inmuebleService.buscarConFiltros(ciudadBusqueda, departamentoBusqueda, avaluoMax);
                logger.info("📊 Exportando {} inmuebles filtrados a PDF", inmuebles.size());
            } else {
                inmuebles = inmuebleService.obtenerTodos();
                logger.info("📊 Exportando {} inmuebles totales a PDF", inmuebles.size());
            }
            
            byte[] pdfData = pdfExportService.exportToPdf(inmuebles);
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "inmuebles_" + timestamp + ".pdf";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfData);
                    
        } catch (IOException e) {
            logger.error("❌ Error al exportar a PDF: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Endpoint para calcular oferta mínima basada en avalúo
    @PostMapping("/calcular-oferta-minima")
    @ResponseBody
    public ResponseEntity<BigDecimal> calcularOfertaMinima(@RequestBody BigDecimal avaluo) {
        try {
            if (avaluo == null || avaluo.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(BigDecimal.ZERO);
            }
            
            BigDecimal ofertaMinima = inmuebleService.calcularOfertaMinima(avaluo);
            logger.info("💰 Calculada oferta mínima: {} para avalúo: {}", ofertaMinima, avaluo);
            
            return ResponseEntity.ok(ofertaMinima);
        } catch (Exception e) {
            logger.error("❌ Error al calcular oferta mínima: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(BigDecimal.ZERO);
        }
    }
    
    // Endpoint para calcular oferta mínima con porcentaje personalizado
    @PostMapping("/calcular-oferta-minima-personalizada")
    @ResponseBody
    public ResponseEntity<BigDecimal> calcularOfertaMinimaPersonalizada(
            @RequestParam BigDecimal avaluo, 
            @RequestParam BigDecimal porcentaje) {
        try {
            if (avaluo == null || avaluo.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(BigDecimal.ZERO);
            }
            
            BigDecimal ofertaMinima = inmuebleService.calcularOfertaMinima(avaluo, porcentaje);
            logger.info("💰 Calculada oferta mínima personalizada: {} para avalúo: {} con {}%", 
                       ofertaMinima, avaluo, porcentaje.multiply(new BigDecimal("100")));
            
            return ResponseEntity.ok(ofertaMinima);
        } catch (Exception e) {
            logger.error("❌ Error al calcular oferta mínima personalizada: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(BigDecimal.ZERO);
        }
    }
}