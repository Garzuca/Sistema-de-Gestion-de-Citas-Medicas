# Sistema de Gestión de Citas Médicas (SCGCM)

[![Estado del Build](https://img.shields.io/badge/build-passing-brightgreen)](https://shields.io/)
[![Versión de Java](https://img.shields.io/badge/java-17-blue.svg)](https://shields.io/)
[![Licencia](https://img.shields.io/badge/license-MIT-green.svg)](https://opensource.org/licenses/MIT)

SCGCM es un sistema backend robusto y escalable para la gestión de citas médicas, construido con Spring Boot. Permite a los pacientes registrarse, iniciar sesión y agendar citas con médicos de diferentes especialidades.

## Características Principales

- **Autenticación Segura:** Utiliza Spring Security con JSON Web Tokens (JWT) para proteger la API.
- **Gestión de Citas:** Lógica de negocio para crear, consultar y gestionar citas médicas.
- **Control de Concurrencia:** Evita la doble reserva de turnos mediante bloqueos a nivel de base de datos.
- **Arquitectura en Capas:** Estructura clara y mantenible (Controlador, Servicio, Repositorio).
- **Base de Datos PostgreSQL:** Persistencia de datos relacional y fiable.

## Cómo Empezar

Sigue estos pasos para tener una instancia del proyecto funcionando localmente.

### Prerrequisitos

- **Java Development Kit (JDK):** Versión 17 o superior.
- **Apache Maven:** Versión 3.8 o superior.
- **PostgreSQL:** Una instancia de base de datos en ejecución.

### Guía Rápida de Instalación

1.  **Clona el repositorio:**
    ```bash
    git clone <URL_DEL_REPOSITORIO>
    cd scgcm
    ```

2.  **Configura tu base de datos:**
    - Crea una base de datos en PostgreSQL llamada `sgcm`.
    - Actualiza `src/main/resources/application.properties` con tus credenciales:
      ```properties
      spring.datasource.username=tu_usuario
      spring.datasource.password=tu_contraseña
      ```

3.  **Ejecuta la aplicación:**
    Usa el Maven Wrapper para compilar y ejecutar el proyecto.
    ```bash
    # En Windows
    ./mvnw.cmd spring-boot:run

    # En Linux/macOS
    ./mvnw spring-boot:run
    ```

La API estará disponible en `http://localhost:8080`.

## Documentación Adicional

Para una comprensión más profunda del proyecto, consulta los siguientes documentos:

- **[Guía para Desarrolladores (`DEVELOPER_GUIDE.md`)]:** Información sobre la arquitectura, diagramas de flujo y troubleshooting.
- **[Referencia de la API (`API_REFERENCE.md`)]:** Documentación detallada de todos los endpoints con ejemplos.
- **[Documentación Técnica (`TECHNICAL_DOCUMENTATION.md`)]:** Detalles sobre el esquema de la base de datos y configuración avanzada del entorno.
- **[Guía de Contribución (`CONTRIBUTING.md`)]:** Cómo puedes contribuir al proyecto.
