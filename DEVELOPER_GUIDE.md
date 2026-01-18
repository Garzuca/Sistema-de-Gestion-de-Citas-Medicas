# Guía para Desarrolladores - SCGCM

Bienvenido a la guía para desarrolladores del Sistema de Gestión de Citas Médicas (SCGCM). Este documento proporciona toda la información necesaria para entender, ejecutar, y contribuir al proyecto.

## Tabla de Contenidos
1. [Arquitectura del Sistema](#1-arquitectura-del-sistema)
2. [Diagramas de Flujo](#2-diagramas-de-flujo)
    - [Flujo de Autenticación (Login)](#21-flujo-de-autenticación-login)
    - [Flujo de Creación de Cita](#22-flujo-de-creación-de-cita)
3. [Guía de Despliegue (Deployment)](#3-guía-de-despliegue-deployment)
4. [Troubleshooting Común](#4-troubleshooting-común)
5. [Ejemplos de Uso por Módulo (API)](#5-ejemplos-de-uso-por-módulo-api)
    - [Autenticación](#51-autenticación)
    - [Especialidades](#52-especialidades)
    - [Médicos](#53-médicos)
    - [Turnos Disponibles](#54-turnos-disponibles)
    - [Citas](#55-citas)

---

## 1. Arquitectura del Sistema

El sistema sigue una arquitectura de capas clásica, común en aplicaciones web construidas con Spring Boot. Esta arquitectura separa las responsabilidades del sistema en capas lógicas, mejorando la mantenibilidad y escalabilidad.

- **Capa de Presentación (Controller):** Expone la API REST. Es responsable de recibir las peticiones HTTP, validarlas (a través de DTOs) y delegar la lógica de negocio a la capa de servicio.
- **Capa de Lógica de Negocio (Service):** Contiene la lógica de negocio principal de la aplicación. Orquesta las operaciones, interactúa con la capa de persistencia y maneja las transacciones.
- **Capa de Persistencia (Repository):** Se encarga de la comunicación con la base de datos. Utiliza Spring Data JPA para abstraer las operaciones CRUD y consultas complejas.
- **Capa de Dominio (Entity):** Representa los objetos del dominio del negocio, mapeados a tablas de la base de datos mediante JPA.
- **Seguridad (Security):** Se gestiona con Spring Security y JSON Web Tokens (JWT) para proteger los endpoints y autenticar a los usuarios.

### Diagrama de Arquitectura General

```mermaid
graph TD
    subgraph "Cliente (Navegador/App)"
        A[Usuario]
    end

    subgraph "Servidor (Spring Boot)"
        B(Capa de Controladores - API REST)
        C(Capa de Servicios - Lógica de Negocio)
        D(Capa de Repositorios - Acceso a Datos)
        E(Base de Datos - PostgreSQL)
        F(Spring Security + JWT)
    end

    A -- Petición HTTP --> B
    B -- Llama a --> C
    C -- Usa --> D
    D -- Accede a --> E
    B -- Protegido por --> F
```

---

## 2. Diagramas de Flujo

A continuación se muestran los diagramas de secuencia para los flujos más importantes del sistema.

### 2.1. Flujo de Autenticación (Login)

```mermaid
sequenceDiagram
    participant Usuario
    participant AuthController
    participant AuthenticationService
    participant JwtService
    participant UsuarioSistemaRepository

    Usuario->>AuthController: POST /auth/login (con username y password)
    AuthController->>AuthenticationService: login(loginRequestDTO)
    AuthenticationService->>UsuarioSistemaRepository: findByUsername(username)
    UsuarioSistemaRepository-->>AuthenticationService: Retorna Optional<UsuarioSistema>
    AuthenticationService->>AuthenticationService: Verifica contraseña
    alt Contraseña Válida
        AuthenticationService->>JwtService: getToken(usuario)
        JwtService-->>AuthenticationService: Retorna JWT
        AuthenticationService-->>AuthController: Retorna AuthResponseDTO (con JWT)
        AuthController-->>Usuario: 200 OK (con JWT)
    else Contraseña Inválida
        AuthenticationService-->>AuthController: Lanza AuthenticationException
        AuthController-->>Usuario: 401 Unauthorized
    end
```

### 2.2. Flujo de Creación de Cita

```mermaid
sequenceDiagram
    participant Usuario
    participant CitaController
    participant CitaService
    participant TurnoDisponibleRepository
    participant CitaRepository
    participant JwtAuthenticationFilter

    Usuario->>CitaController: POST /citas/crear (con CitaRequestDTO y Token JWT)
    JwtAuthenticationFilter->>JwtAuthenticationFilter: Valida el Token JWT
    CitaController->>CitaService: crearCita(citaRequestDTO)
    CitaService->>TurnoDisponibleRepository: findById(turnoId)
    TurnoDisponibleRepository-->>CitaService: Retorna Optional<TurnoDisponible>
    alt Turno Disponible
        CitaService->>CitaService: Valida que el turno esté libre
        CitaService->>CitaRepository: save(nuevaCita)
        CitaRepository-->>CitaService: Retorna Cita guardada
        CitaService->>TurnoDisponibleRepository: save(turnoActualizado)
        TurnoDisponibleRepository-->>CitaService: Retorna Turno actualizado
        CitaService-->>CitaController: Retorna CitaResponseDTO
        CitaController-->>Usuario: 201 Created (con datos de la cita)
    else Turno No Disponible o No Existe
        CitaService-->>CitaController: Lanza BusinessException o ResourceNotFoundException
        CitaController-->>Usuario: 400 Bad Request o 404 Not Found
    end
```

---

## 3. Guía de Despliegue (Deployment)

Sigue estos pasos para configurar y ejecutar el proyecto en un entorno de desarrollo local.

### Prerrequisitos
- **Java Development Kit (JDK):** Versión 17 o superior.
- **Apache Maven:** Versión 3.8 o superior.
- **PostgreSQL:** Una instancia de base de datos en ejecución.

### Pasos

1.  **Clonar el Repositorio:**
    ```bash
    git clone <URL_DEL_REPOSITORIO>
    cd scgcm
    ```

2.  **Configurar la Base de Datos:**
    - Asegúrate de que tu servidor PostgreSQL esté en ejecución.
    - Crea una base de datos llamada `sgcm`.
    - Modifica el archivo `src/main/resources/application.properties` con tus credenciales de PostgreSQL si son diferentes a las predeterminadas:
      ```properties
      spring.datasource.url=jdbc:postgresql://localhost:5432/sgcm
      spring.datasource.username=tu_usuario
      spring.datasource.password=tu_contraseña
      ```

3.  **Compilar el Proyecto:**
    Usa el Maven Wrapper incluido para compilar el proyecto. Esto descargará todas las dependencias necesarias.
    ```bash
    # En Windows
    ./mvnw.cmd clean install

    # En Linux/macOS
    ./mvnw clean install
    ```

4.  **Ejecutar la Aplicación:**
    Una vez compilado, puedes ejecutar la aplicación con el siguiente comando:
    ```bash
    # En Windows
    ./mvnw.cmd spring-boot:run

    # En Linux/macOS
    ./mvnw spring-boot:run
    ```
    La aplicación se iniciará y estará disponible en `http://localhost:8080`.

---

## 4. Troubleshooting Común

- **Error: `java.net.BindException: Address already in use`**
  - **Causa:** El puerto `8080` ya está siendo utilizado por otra aplicación.
  - **Solución:** Detén la aplicación que usa el puerto o cambia el puerto en `application.properties` (ej. `server.port=8081`).

- **Error: `org.postgresql.util.PSQLException: Connection to localhost:5432 refused`**
  - **Causa:** El servidor de PostgreSQL no está en ejecución o no es accesible en la dirección configurada.
  - **Solución:** Verifica que PostgreSQL esté activo y que las credenciales en `application.properties` sean correctas.

- **Error: `403 Forbidden` en endpoints protegidos**
  - **Causa:** No se está enviando un Token JWT válido en la cabecera `Authorization`.
  - **Solución:** Asegúrate de obtener un token a través del endpoint `/auth/login` y adjuntarlo en las peticiones posteriores como `Authorization: Bearer <tu_token>`.

- **Errores de CORS (Cross-Origin Resource Sharing)**
  - **Causa:** Si se consume la API desde un frontend en un dominio diferente, el navegador bloqueará las peticiones.
  - **Solución:** Configura los orígenes permitidos en `SecurityConfig.java` usando `@CrossOrigin` en los controladores o configurando un `CorsConfigurationSource`.

---

## 5. Ejemplos de Uso por Módulo (API)

A continuación se muestran ejemplos de cómo interactuar con los endpoints principales de la API usando `curl`.

### 5.1. Autenticación

#### Registrar un nuevo usuario (Paciente)
```bash
curl -X POST http://localhost:8080/auth/register 
-H "Content-Type: application/json" 
-d '{ "username": "paciente1", "password": "password123", "nombre": "Juan", "apellido": "Perez", "dni": "12345678", "fechaNacimiento": "1990-01-15" }'
```

#### Iniciar Sesión para obtener un Token
```bash
curl -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d 
{
    "username": "paciente1",
    "password": "password123"
}
```
**Respuesta:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### 5.2. Especialidades

*Se requiere Token JWT para los siguientes endpoints.*

#### Obtener todas las especialidades
```bash
curl -X GET http://localhost:8080/especialidades \
-H "Authorization: Bearer <tu_token>"
```

### 5.3. Médicos

#### Obtener todos los médicos
```bash
curl -X GET http://localhost:8080/medicos \
-H "Authorization: Bearer <tu_token>"
```

#### Obtener médicos por especialidad
```bash
curl -X GET http://localhost:8080/medicos/especialidad/1 \
-H "Authorization: Bearer <tu_token>"
```

### 5.4. Turnos Disponibles

#### Obtener turnos disponibles para un médico en una fecha específica
```bash
curl -X GET http://localhost:8080/turnos/disponibles?medicoId=1&fecha=2025-09-15 \
-H "Authorization: Bearer <tu_token>"
```

### 5.5. Citas

#### Crear una nueva cita
```bash
curl -X POST http://localhost:8080/citas/crear \
-H "Content-Type: application/json" \
-H "Authorization: Bearer <tu_token>" \
-d 
{
    "pacienteId": 1,
    "turnoId": 5
}
```

#### Obtener citas de un paciente
```bash
curl -X GET http://localhost:8080/citas/paciente/1 \
-H "Authorization: Bearer <tu_token>"
```

