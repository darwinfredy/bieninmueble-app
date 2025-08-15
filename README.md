# Bienes Inmuebles App

Aplicación web para la gestión de bienes inmuebles desarrollada con Spring Boot.

## 🚀 Características

- **Gestión completa de inmuebles**: CRUD completo con validación
- **Búsqueda avanzada**: Filtros por tipo, categoría, ciudad, precio y habitaciones
- **Interfaz web moderna**: Diseño responsivo con Bootstrap 5
- **API REST**: Endpoints para integración con otros sistemas
- **Base de datos flexible**: Soporte para H2 (desarrollo) y MySQL (producción)
- **DevTools**: Recarga automática durante el desarrollo

## 🛠️ Tecnologías Utilizadas

- **Backend**: Spring Boot 3.2.0, Spring Data JPA, Spring MVC
- **Base de Datos**: H2 (desarrollo), MySQL (producción)
- **Frontend**: Thymeleaf, Bootstrap 5, Font Awesome
- **Herramientas**: Maven, Lombok, DevTools
- **Java**: Versión 17

## 📋 Prerrequisitos

- Java 17 o superior
- Maven 3.6 o superior
- IDE recomendado: IntelliJ IDEA, Eclipse, o VS Code

## 🔧 Instalación

1. **Clonar el repositorio**
   ```bash
   git clone <url-del-repositorio>
   cd bieninmueble-app
   ```

2. **Compilar el proyecto**
   ```bash
   mvn clean compile
   ```

3. **Ejecutar la aplicación**
   ```bash
   mvn spring-boot:run
   ```

4. **Acceder a la aplicación**
   - Aplicación web: http://localhost:8080
   - Console H2: http://localhost:8080/h2-console
   - Credenciales H2: usuario `sa`, contraseña `password`

## 📁 Estructura del Proyecto

```
src/
├── main/
│   ├── java/com/bieninmueble/app/
│   │   ├── BienInmuebleApplication.java      # Clase principal
│   │   ├── controller/                       # Controladores MVC
│   │   │   ├── HomeController.java
│   │   │   └── InmuebleController.java
│   │   ├── model/                           # Entidades JPA
│   │   │   └── Inmueble.java
│   │   ├── repository/                      # Repositorios JPA
│   │   │   └── InmuebleRepository.java
│   │   └── service/                         # Lógica de negocio
│   │       └── InmuebleService.java
│   └── resources/
│       ├── application.properties           # Configuración
│       └── templates/                      # Plantillas Thymeleaf
│           ├── home.html
│           ├── about.html
│           └── inmuebles/
│               ├── lista.html
│               ├── formulario.html
│               └── detalle.html
└── test/                                   # Pruebas unitarias
```

## 🎯 Funcionalidades

### Gestión de Inmuebles
- ✅ Crear nuevo inmueble
- ✅ Editar inmueble existente
- ✅ Eliminar inmueble
- ✅ Ver detalles del inmueble
- ✅ Listar todos los inmuebles

### Búsqueda y Filtros
- ✅ Búsqueda por tipo (Venta, Alquiler)
- ✅ Filtro por categoría (Casa, Apartamento, etc.)
- ✅ Búsqueda por ciudad
- ✅ Filtro por rango de precios
- ✅ Filtro por número de habitaciones
- ✅ Búsqueda avanzada combinando múltiples criterios

### API REST
- ✅ GET `/api/inmuebles` - Listar todos
- ✅ GET `/api/inmuebles/{id}` - Obtener por ID
- ✅ POST `/api/inmuebles` - Crear nuevo
- ✅ PUT `/api/inmuebles/{id}` - Actualizar
- ✅ DELETE `/api/inmuebles/{id}` - Eliminar

## 🔧 Configuración

### Base de Datos H2 (Desarrollo)
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=password
spring.h2.console.enabled=true
```

### Base de Datos MySQL (Producción)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bieninmueble
spring.datasource.username=root
spring.datasource.password=password
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

## 🧪 Pruebas

Ejecutar las pruebas unitarias:
```bash
mvn test
```

## 📦 Empaquetado

Crear el JAR ejecutable:
```bash
mvn clean package
```

Ejecutar el JAR:
```bash
java -jar target/bieninmueble-app-0.0.1-SNAPSHOT.jar
```

## 🌐 Endpoints Principales

| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/` | Página de inicio |
| GET | `/inmuebles` | Lista de inmuebles |
| GET | `/inmuebles/{id}` | Detalle de inmueble |
| GET | `/inmuebles/nuevo` | Formulario nuevo inmueble |
| POST | `/inmuebles` | Crear inmueble |
| GET | `/inmuebles/{id}/editar` | Formulario editar inmueble |
| POST | `/inmuebles/{id}` | Actualizar inmueble |
| POST | `/inmuebles/{id}/eliminar` | Eliminar inmueble |
| GET | `/inmuebles/buscar` | Búsqueda con filtros |
| GET | `/about` | Página Acerca de |

## 🔄 Desarrollo

### Recarga Automática
La aplicación incluye Spring DevTools que permite:
- Recarga automática al cambiar archivos
- LiveReload para actualizar el navegador
- Configuración automática de propiedades

### Logging
```properties
logging.level.com.bieninmueble.app=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

## 📝 Modelo de Datos

### Entidad Inmueble
- `id`: Identificador único
- `titulo`: Título del inmueble
- `descripcion`: Descripción detallada
- `precio`: Precio del inmueble
- `direccion`: Dirección completa
- `ciudad`: Ciudad donde se ubica
- `codigoPostal`: Código postal
- `tipo`: VENTA, ALQUILER, VENTA_ALQUILER
- `categoria`: CASA, APARTAMENTO, TERRENO, OFICINA, LOCAL
- `habitaciones`: Número de habitaciones
- `banos`: Número de baños
- `metrosCuadrados`: Superficie en metros cuadrados
- `disponible`: Estado de disponibilidad
- `fechaCreacion`: Fecha de creación del registro
- `fechaActualizacion`: Fecha de última actualización

## 🤝 Contribución

1. Fork el proyecto
2. Crear una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abrir un Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

## 📞 Contacto

- **Desarrollador**: [Tu Nombre]
- **Email**: [tu-email@ejemplo.com]
- **Proyecto**: [https://github.com/tu-usuario/bieninmueble-app]

## 🚀 Roadmap

### Versión 1.1
- [ ] Autenticación de usuarios
- [ ] Roles y permisos
- [ ] Subida de imágenes
- [ ] Notificaciones por email

### Versión 1.2
- [ ] API REST completa
- [ ] Documentación con Swagger
- [ ] Tests de integración
- [ ] Dockerización

### Versión 1.3
- [ ] Reportes y estadísticas
- [ ] Dashboard administrativo
- [ ] Despliegue en la nube
- [ ] Monitoreo y logging avanzado 