package com.bieninmueble.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 20)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol")
    private Rol rol = Rol.USER;

    @Column(nullable = false)
    private boolean activo = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_membresia")
    private EstadoMembresia estadoMembresia = EstadoMembresia.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_activacion")
    private TipoActivacion tipoActivacion = TipoActivacion.SIN_ASIGNAR;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_activacion")
    private LocalDateTime fechaActivacion;

    @Column(name = "fecha_vencimiento")
    private LocalDateTime fechaVencimiento;

    @Column(name = "meses_activacion")
    private Integer mesesActivacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public enum Rol {
        USER("Usuario"),
        ADMIN("Administrador");

        private final String descripcion;

        Rol(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    public enum EstadoMembresia {
        ACTIVO("Activo"),
        INACTIVO("Inactivo"),
        PENDIENTE("Pendiente"),
        VENCIDO("Vencido");

        private final String descripcion;

        EstadoMembresia(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    public enum TipoActivacion {
        SIN_ASIGNAR("Sin Asignar"),
        MESES("Por Meses"),
        ANUAL("Por Año"),
        DIARIO("Por Día"),
        PENDIENTE("Pendiente"),
        INDEFINIDO("Indefinido");

        private final String descripcion;

        TipoActivacion(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
        if (fechaActivacion == null) {
            fechaActivacion = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    // Método para verificar si el usuario está vencido
    public boolean isVencido() {
        if (tipoActivacion == TipoActivacion.INDEFINIDO) {
            return false;
        }
        return fechaVencimiento != null && LocalDateTime.now().isAfter(fechaVencimiento);
    }

    // Método para obtener el estado de membresía actualizado
    public EstadoMembresia getEstadoMembresiaActual() {
        // Si el tipo de activación es SIN_ASIGNAR o PENDIENTE, el estado es PENDIENTE
        if (tipoActivacion == TipoActivacion.SIN_ASIGNAR || tipoActivacion == TipoActivacion.PENDIENTE) {
            return EstadoMembresia.PENDIENTE;
        }
        
        // Verificar si está vencido (aplica para MESES, ANUAL, DIARIO)
        if (isVencido()) {
            return EstadoMembresia.VENCIDO;
        }
        
        // Si hay un estado manual de membresía establecido, respetarlo
        if (estadoMembresia != null) {
            return estadoMembresia;
        }
        
        // Para INDEFINIDO, siempre activo si no está vencido
        if (tipoActivacion == TipoActivacion.INDEFINIDO) {
            return EstadoMembresia.ACTIVO;
        }
        
        return EstadoMembresia.ACTIVO;
    }

    // Método para obtener el nombre completo
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    // Implementación de UserDetails
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo && !isVencido();
    }
}
