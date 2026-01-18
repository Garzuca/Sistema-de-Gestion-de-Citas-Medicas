# Referencia de la API - SCGCM

Esta sección proporciona una documentación detallada de todos los endpoints disponibles en la API del Sistema de Gestión de Citas Médicas.

**URL Base:** `http://localhost:8080`

## Autenticación

Endpoints para el registro e inicio de sesión de usuarios.

### Registrar un nuevo usuario (Paciente)
- **Endpoint:** `POST /auth/register`
- **Descripción:** Crea un nuevo usuario con rol de `PACIENTE`.
- **Cuerpo de la Petición (`application/json`):
  ```json
  {
      "username": "paciente1",
      "password": "password123",
      "nombre": "Juan",
      "apellido": "Perez",
      "dni": "12345678",
      "fechaNacimiento": "1990-01-15"
  }
  ```
- **Ejemplo con `curl`:**
  ```bash
  curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username": "paciente1", "password": "password123", "nombre": "Juan", "apellido": "Perez", "dni": "12345678", "fechaNacimiento": "1990-01-15"}'
  ```

### Iniciar Sesión para obtener un Token
- **Endpoint:** `POST /auth/login`
- **Descripción:** Autentica a un usuario y devuelve un token JWT si las credenciales son correctas.
- **Cuerpo de la Petición (`application/json`):
  ```json
  {
      "username": "paciente1",
      "password": "password123"
  }
  ```
- **Respuesta Exitosa (200 OK):**
  ```json
  {
      "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
  ```
- **Ejemplo con `curl`:**
  ```bash
  curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "paciente1", "password": "password123"}'
  ```

---

## Especialidades

Endpoints para gestionar las especialidades médicas. **Requiere autenticación JWT.**

### Obtener todas las especialidades
- **Endpoint:** `GET /especialidades`
- **Descripción:** Devuelve una lista de todas las especialidades médicas disponibles.
- **Ejemplo con `curl`:**
  ```bash
  curl -X GET http://localhost:8080/especialidades \
  -H "Authorization: Bearer <tu_token>"
  ```

---

## Médicos

Endpoints para consultar información sobre los médicos. **Requiere autenticación JWT.**

### Obtener todos los médicos
- **Endpoint:** `GET /medicos`
- **Descripción:** Devuelve una lista de todos los médicos registrados en el sistema.
- **Ejemplo con `curl`:**
  ```bash
  curl -X GET http://localhost:8080/medicos \
  -H "Authorization: Bearer <tu_token>"
  ```

### Obtener médicos por especialidad
- **Endpoint:** `GET /medicos/especialidad/{especialidadId}`
- **Descripción:** Devuelve una lista de médicos que pertenecen a una especialidad específica.
- **Parámetros de Ruta:**
  - `especialidadId` (Integer): El ID de la especialidad.
- **Ejemplo con `curl`:**
  ```bash
  curl -X GET http://localhost:8080/medicos/especialidad/1 \
  -H "Authorization: Bearer <tu_token>"
  ```

---

## Turnos Disponibles

Endpoints para consultar los turnos de los médicos. **Requiere autenticación JWT.**

### Obtener turnos disponibles
- **Endpoint:** `GET /turnos/disponibles`
- **Descripción:** Devuelve los turnos disponibles para un médico en una fecha específica.
- **Parámetros de Consulta:**
  - `medicoId` (Long): El ID del médico.
  - `fecha` (String): La fecha a consultar en formato `YYYY-MM-DD`.
- **Ejemplo con `curl`:**
  ```bash
  curl -X GET "http://localhost:8080/turnos/disponibles?medicoId=1&fecha=2025-09-15" \
  -H "Authorization: Bearer <tu_token>"
  ```

---

## Citas

Endpoints para la gestión de citas médicas. **Requiere autenticación JWT.**

### Crear una nueva cita
- **Endpoint:** `POST /citas/crear`
- **Descripción:** Permite a un paciente agendar una nueva cita asociándola a un turno disponible.
- **Cuerpo de la Petición (`application/json`):
  ```json
  {
      "pacienteId": 1,
      "turnoId": 5
  }
  ```
- **Ejemplo con `curl`:**
  ```bash
  curl -X POST http://localhost:8080/citas/crear \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <tu_token>" \
  -d '{"pacienteId": 1, "turnoId": 5}'
  ```

### Obtener citas de un paciente
- **Endpoint:** `GET /citas/paciente/{pacienteId}`
- **Descripción:** Devuelve una lista de todas las citas agendadas por un paciente específico.
- **Parámetros de Ruta:**
  - `pacienteId` (Long): El ID del paciente.
- **Ejemplo con `curl`:**
  ```bash
  curl -X GET http://localhost:8080/citas/paciente/1 \
  -H "Authorization: Bearer <tu_token>"
  ```

### Obtener citas de un médico
- **Endpoint:** `GET /citas/medico/{medicoId}`
- **Descripción:** Devuelve una lista de todas las citas asignadas a un médico específico.
- **Parámetros de Ruta:**
  - `medicoId` (Long): El ID del médico.
- **Ejemplo con `curl`:**
  ```bash
  curl -X GET http://localhost:8080/citas/medico/1 \
  -H "Authorization: Bearer <tu_token>"
  ```
