# Documentación Técnica - SCGCM

Este documento proporciona una visión técnica profunda del Sistema de Gestión de Citas Médicas (SCGCM), destinado a desarrolladores que necesitan entender el funcionamiento interno del sistema.

## Tabla de Contenidos
1. [Documentación del Esquema de la Base de Datos](#1-documentación-del-esquema-de-la-base-de-datos)
    - [Diagrama Entidad-Relación (ERD)](#11-diagrama-entidad-relación-erd)
    - [Descripción de Entidades](#12-descripción-de-entidades)
2. [Guía de Configuración del Entorno](#2-guía-de-configuración-del-entorno)
3. [Funciones Complejas Documentadas](#3-funciones-complejas-documentadas)

---

## 1. Documentación del Esquema de la Base de Datos

### 1.1. Diagrama Entidad-Relación (ERD)

El siguiente diagrama Mermaid ilustra las relaciones entre las principales entidades del sistema.

```mermaid
erDiagram
    PACIENTE ||--o{ CITA : "tiene"
    ESPECIALIDAD ||--o{ CITA : "es_para"
    ESPECIALIDAD ||--o{ MEDICO : "tiene"
    MEDICO ||--o{ TURNO_DISPONIBLE : "tiene"
    CITA ||--o{ LOG_CITA : "registra"
    USUARIO_SISTEMA ||--|{ PACIENTE : "es_un"
    USUARIO_SISTEMA ||--|{ MEDICO : "es_un"

    PACIENTE {
        Long id PK
        String nombre
        String apellido
        String dni
        LocalDate fechaNacimiento
        Long usuario_sistema_id FK
    }
    CITA {
        Integer id PK
        Long paciente_id FK
        Integer especialidad_id FK
        LocalDate fecha
        String estado
        LocalDateTime creadoEn
    }
    ESPECIALIDAD {
        Integer id PK
        String nombre
    }
    MEDICO {
        Long id PK
        String nombre
        String apellido
        Integer especialidad_id FK
        Long usuario_sistema_id FK
    }
    TURNO_DISPONIBLE {
        Integer id PK
        Long medico_id FK
        LocalDate fecha
        Integer fichasDisponibles
    }
    LOG_CITA {
        Integer id PK
        Integer cita_id FK
        String accion
        LocalDateTime timestamp
    }
    USUARIO_SISTEMA {
        Long id PK
        String username
        String password
        String rol
    }
```

### 1.2. Descripción de Entidades

- **UsuarioSistema:** Entidad base para la autenticación. Almacena credenciales (`username`, `password`) y el rol (`PACIENTE`, `MEDICO`, `ADMIN`).
- **Paciente:** Extiende `UsuarioSistema`. Representa a un paciente con sus datos personales.
- **Medico:** Extiende `UsuarioSistema`. Representa a un médico y su especialidad.
- **Especialidad:** Catálogo de especialidades médicas.
- **TurnoDisponible:** Representa la cantidad de "fichas" o cupos que un médico tiene disponibles para una fecha específica.
- **Cita:** Entidad central que conecta a un `Paciente` con una `Especialidad` en una `fecha` determinada. Su estado puede ser `PENDIENTE`, `CONFIRMADA`, `CANCELADA`, etc.
- **LogCita:** Registra un historial de cambios de estado para cada `Cita`, sirviendo como una auditoría.

---

## 2. Guía de Configuración del Entorno

Esta guía detalla los pasos para configurar el entorno de desarrollo.

### 1. Software Requerido
- **IDE:** IntelliJ IDEA o VS Code (con extensiones de Java).
- **JDK:** Java 17.
- **Base de Datos:** PostgreSQL 13 o superior.
- **Cliente de BD:** DBeaver o pgAdmin.

### 2. Configuración de la Base de Datos
1.  Instala PostgreSQL.
2.  Usando un cliente de base de datos, ejecuta el siguiente comando para crear la base de datos:
    ```sql
    CREATE DATABASE sgcm;
    ```
3.  No es necesario crear las tablas manualmente. Spring Data JPA las generará o actualizará automáticamente al iniciar la aplicación, gracias a la propiedad `spring.jpa.hibernate.ddl-auto=update` en `application.properties`.

### 3. Configuración del Proyecto
1.  Clona el repositorio.
2.  Abre el proyecto en tu IDE.
3.  **Configura las variables de entorno:** Aunque la configuración actual se encuentra en `application.properties`, es una buena práctica externalizar los datos sensibles. Para este proyecto, la clave secreta del JWT es un candidato ideal.
    - En IntelliJ IDEA, ve a `Run/Debug Configurations` -> `scgcm` -> `Environment variables` y añade:
      ```
      JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
      ```
    - Luego, modifica `application.properties` para leer esta variable:
      ```properties
      jwt.secret=${JWT_SECRET}
      ```
4.  **Credenciales de la Base de Datos:**
    - Modifica `application.properties` con tu usuario y contraseña de PostgreSQL:
      ```properties
      spring.datasource.username=postgres
      spring.datasource.password=tu_contraseña_super_secreta
      ```

### 4. Ejecutar y Depurar
- Ejecuta la clase `ScgcmApplication.java` desde tu IDE.
- La aplicación estará disponible en `http://localhost:8080`.
- Puedes usar el depurador del IDE para establecer puntos de interrupción y analizar el código en tiempo de ejecución.

---

## 3. Funciones Complejas Documentadas

Para mejorar la mantenibilidad, las funciones con lógica de negocio crítica o compleja han sido documentadas directamente en el código fuente usando el formato Javadoc.

### `CitaServiceImpl.create()`
Esta es la función más crítica del sistema, ya que maneja la creación de citas. Incluye lógica para:
- **Validación de Reglas de Negocio:** Verifica límites de citas por paciente, restricciones de tiempo y existencia de entidades.
- **Manejo de Concurrencia:** Utiliza un bloqueo pesimista a nivel de base de datos (`PESSIMISTIC_WRITE`) en la entidad `TurnoDisponible` para evitar que dos usuarios tomen el mismo turno simultáneamente.

Se recomienda encarecidamente leer los comentarios Javadoc detallados directamente en el método `create` dentro de la clase `CitaServiceImpl.java` para una comprensión completa de su funcionamiento.
