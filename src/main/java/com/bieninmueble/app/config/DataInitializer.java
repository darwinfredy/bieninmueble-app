package com.bieninmueble.app.config;

import com.bieninmueble.app.model.Inmueble;
import com.bieninmueble.app.model.Usuario;
import com.bieninmueble.app.repository.InmuebleRepository;
import com.bieninmueble.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private InmuebleRepository inmuebleRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Crear usuario administrador por defecto si no existe
        if (usuarioRepository.findByEmail("admin@bieninmueble.com").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setApellido("Sistema");
            admin.setEmail("admin@bieninmueble.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setTelefono("3001234567");
            admin.setRol(Usuario.Rol.ADMIN);
            admin.setActivo(true);
            admin.setTipoActivacion(Usuario.TipoActivacion.INDEFINIDO);
            usuarioRepository.save(admin);
            
            System.out.println("Usuario administrador creado:");
            System.out.println("Email: admin@bieninmueble.com");
            System.out.println("Contraseña: admin123");
        }
        // Crear y guardar 3 registros de ejemplo

        Inmueble registro1 = new Inmueble();
        registro1.setDescripcion("Casa Moderna en Zona Residencial");
        registro1.setFechadecitacion(LocalDate.of(2024, 10, 1));
        registro1.setCiudad("Bogotá");
        registro1.setDepartamento("Cundinamarca");
        registro1.setBieninmueble("Casa en zona residencial");
        registro1.setAvaluo(new BigDecimal("250000000.00"));
        registro1.setOfertaminima(new BigDecimal("230000000.00"));
        registro1.setBienmueble(false);
        inmuebleRepository.save(registro1);

        Inmueble registro2 = new Inmueble();
        registro2.setDescripcion("Apartamento Céntrico con acabados de lujo");
        registro2.setFechadecitacion(LocalDate.of(2024, 9, 25));
        registro2.setCiudad("Medellín");
        registro2.setDepartamento("Antioquia");
        registro2.setBieninmueble("Apartamento en El Poblado");
        registro2.setAvaluo(new BigDecimal("450000000.00"));
        registro2.setOfertaminima(new BigDecimal("430000000.00"));
        registro2.setBienmueble(false);
        inmuebleRepository.save(registro2);

        Inmueble registro3 = new Inmueble();
        registro3.setDescripcion("Peritaje de vehículo de alta gama");
        registro3.setFechadecitacion(LocalDate.of(2024, 11, 5));
        registro3.setCiudad("Cali");
        registro3.setDepartamento("Valle del Cauca");
        registro3.setBieninmueble("Mercedes-Benz Clase C");
        registro3.setAvaluo(new BigDecimal("180000000.00"));
        registro3.setOfertaminima(new BigDecimal("175000000.00"));
        registro3.setBienmueble(true);
        inmuebleRepository.save(registro3);

        // Registro 4
        Inmueble registro4 = new Inmueble();
        registro4.setDescripcion("Finca ganadera con instalaciones completas");
        registro4.setFechadecitacion(LocalDate.of(2024, 12, 10));
        registro4.setCiudad("Montería");
        registro4.setDepartamento("Córdoba");
        registro4.setBieninmueble("Finca El Paraíso");
        registro4.setAvaluo(new BigDecimal("1200000000.00"));
        registro4.setOfertaminima(new BigDecimal("1100000000.00"));
        registro4.setBienmueble(false);
        inmuebleRepository.save(registro4);

        // Registro 5
        Inmueble registro5 = new Inmueble();
        registro5.setDescripcion("Motocicleta deportiva para avalúo");
        registro5.setFechadecitacion(LocalDate.of(2024, 10, 22));
        registro5.setCiudad("Neiva");
        registro5.setDepartamento("Huila");
        registro5.setBieninmueble("Yamaha R1 2023");
        registro5.setAvaluo(new BigDecimal("85000000.00"));
        registro5.setOfertaminima(new BigDecimal("80000000.00"));
        registro5.setBienmueble(true);
        inmuebleRepository.save(registro5);

        // Registro 6
        Inmueble registro6 = new Inmueble();
        registro6.setDescripcion("Edificio comercial de 5 pisos");
        registro6.setFechadecitacion(LocalDate.of(2024, 11, 18));
        registro6.setCiudad("Popayán");
        registro6.setDepartamento("Cauca");
        registro6.setBieninmueble("Edificio Centro Histórico");
        registro6.setAvaluo(new BigDecimal("2800000000.00"));
        registro6.setOfertaminima(new BigDecimal("2600000000.00"));
        registro6.setBienmueble(false);
        inmuebleRepository.save(registro6);

        // Registro 7
        Inmueble registro7 = new Inmueble();
        registro7.setDescripcion("Camión de carga pesada");
        registro7.setFechadecitacion(LocalDate.of(2024, 9, 12));
        registro7.setCiudad("Valledupar");
        registro7.setDepartamento("Cesar");
        registro7.setBieninmueble("Volvo FH16 750");
        registro7.setAvaluo(new BigDecimal("320000000.00"));
        registro7.setOfertaminima(new BigDecimal("300000000.00"));
        registro7.setBienmueble(true);
        inmuebleRepository.save(registro7);

        // Registro 8
        Inmueble registro8 = new Inmueble();
        registro8.setDescripcion("Casa de playa con acceso privado");
        registro8.setFechadecitacion(LocalDate.of(2024, 12, 5));
        registro8.setCiudad("Riohacha");
        registro8.setDepartamento("La Guajira");
        registro8.setBieninmueble("Casa Playa Cristal");
        registro8.setAvaluo(new BigDecimal("680000000.00"));
        registro8.setOfertaminima(new BigDecimal("620000000.00"));
        registro8.setBienmueble(false);
        inmuebleRepository.save(registro8);

        // Registro 9
        Inmueble registro9 = new Inmueble();
        registro9.setDescripcion("Maquinaria de construcción especializada");
        registro9.setFechadecitacion(LocalDate.of(2024, 10, 30));
        registro9.setCiudad("Sincelejo");
        registro9.setDepartamento("Sucre");
        registro9.setBieninmueble("Grúa Torre Liebherr");
        registro9.setAvaluo(new BigDecimal("850000000.00"));
        registro9.setOfertaminima(new BigDecimal("800000000.00"));
        registro9.setBienmueble(true);
        inmuebleRepository.save(registro9);

        // Registro 10
        Inmueble registro10 = new Inmueble();
        registro10.setDescripcion("Apartaestudio en zona universitaria");
        registro10.setFechadecitacion(LocalDate.of(2024, 11, 25));
        registro10.setCiudad("Tunja");
        registro10.setDepartamento("Boyacá");
        registro10.setBieninmueble("Apartaestudio Campus");
        registro10.setAvaluo(new BigDecimal("120000000.00"));
        registro10.setOfertaminima(new BigDecimal("110000000.00"));
        registro10.setBienmueble(false);
        inmuebleRepository.save(registro10);

        // Registro 11
        Inmueble registro11 = new Inmueble();
        registro11.setDescripcion("Lancha de recreo con motor fuera de borda");
        registro11.setFechadecitacion(LocalDate.of(2024, 9, 8));
        registro11.setCiudad("Quibdó");
        registro11.setDepartamento("Chocó");
        registro11.setBieninmueble("Lancha Boston Whaler");
        registro11.setAvaluo(new BigDecimal("150000000.00"));
        registro11.setOfertaminima(new BigDecimal("140000000.00"));
        registro11.setBienmueble(true);
        inmuebleRepository.save(registro11);

        // Registro 12
        Inmueble registro12 = new Inmueble();
        registro12.setDescripcion("Hacienda cafetera con beneficiadero");
        registro12.setFechadecitacion(LocalDate.of(2024, 12, 15));
        registro12.setCiudad("Florencia");
        registro12.setDepartamento("Caquetá");
        registro12.setBieninmueble("Hacienda San José");
        registro12.setAvaluo(new BigDecimal("950000000.00"));
        registro12.setOfertaminima(new BigDecimal("900000000.00"));
        registro12.setBienmueble(false);
        inmuebleRepository.save(registro12);

        // Registro 13
        Inmueble registro13 = new Inmueble();
        registro13.setDescripcion("Vehículo eléctrico de última generación");
        registro13.setFechadecitacion(LocalDate.of(2024, 10, 5));
        registro13.setCiudad("Mocoa");
        registro13.setDepartamento("Putumayo");
        registro13.setBieninmueble("Tesla Model S Plaid");
        registro13.setAvaluo(new BigDecimal("450000000.00"));
        registro13.setOfertaminima(new BigDecimal("420000000.00"));
        registro13.setBienmueble(true);
        inmuebleRepository.save(registro13);
    }
}