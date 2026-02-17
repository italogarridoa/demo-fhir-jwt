# Demo FHIR + JWT — Módulo de Citas Clínicas (Spring Boot + PostgreSQL)

Backend demo de un módulo de citas clínicas (EHR) que modela el flujo:
**Paciente → Médico (Practitioner) → Cita (Appointment) → Encuentro (Encounter)**,
incluyendo **CRUD REST**, **validaciones**, **manejo de errores**, **PostgreSQL en Docker**,
**autenticación JWT** y **endpoints FHIR R4** (facade).

---

## Requisitos

- Java 21+
- Maven 3.9+
- Docker + Docker Compose
- (Opcional) Postman para pruebas

---

## 1) Clonar el repositorio

```bash
git clone <https://github.com/italogarridoa/demo-fhir-jwt>
cd demo_fhir
