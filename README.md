# Demo FHIR + JWT — Módulo de Citas Clínicas (Spring Boot + PostgreSQL)

Backend demo de un módulo de citas clínicas (EHR) que modela el flujo:
**Paciente → Médico (Practitioner) → Cita (Appointment) → Encuentro (Encounter)**,
incluyendo **CRUD REST**, **validaciones**, **manejo de errores**, **PostgreSQL en Docker**,
**autenticación JWT** y **endpoints FHIR R4** (facade).

---

## Requisitos

- Docker Desktop (incluye Docker Compose) para ejecutar la aplicación completa en contenedores.
- Java 21+ solo si ejecutas la API directamente en macOS; no necesitas instalar Maven porque se usa `./mvnw`.
- (Opcional) Postman para pruebas

---

## Preparación local

```bash
git clone https://github.com/italogarridoa/demo-fhir-jwt.git
cd demo-fhir-jwt
cp .env.example .env
```

Edita `.env` y cambia `POSTGRES_PASSWORD` y `APP_JWT_SECRET`. La clave JWT debe tener al menos 32 bytes; usa una clave aleatoria y no reutilices la clave de desarrollo en producción. `.env` está excluido de Git.

### Ejecutar todo en Docker

Desde la carpeta del proyecto, inicia PostgreSQL y la API:

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f api
```

La API queda disponible en `http://localhost:8080` (o en el puerto indicado por `APP_PORT` en `.env`). Si el puerto `8080` está ocupado, cambia `APP_PORT` en `.env`, por ejemplo a `8081`. Compose espera a que PostgreSQL esté listo antes de iniciar la API. Para detener los servicios ejecuta `docker compose down`; para borrar también los datos persistidos de PostgreSQL, ejecuta `docker compose down -v`.

### Ejecutar la API en macOS y solo PostgreSQL en Docker

En lugar de iniciar el servicio `api` de Compose, levanta solo PostgreSQL y ejecuta Spring Boot en la terminal:

```bash
set -a
. ./.env
set +a
docker compose up -d postgres
./mvnw spring-boot:run
```

En este modo, `.env` usa `DB_HOST=localhost`; la API queda disponible en `http://localhost:8080`. No ejecutes simultáneamente este modo y el servicio `api` de Compose, porque ambos intentarían usar el mismo puerto.

## Pruebas automáticas

El workflow de GitHub Actions en `.github/workflows/api-integration.yml` se ejecuta en cada `push`, Pull Request o ejecución manual. Levanta un PostgreSQL temporal y ejecuta `./mvnw test`; no requiere los Secrets ni Variables de despliegue del repositorio. La prueba de integración inicia sesión, crea y consulta paciente, profesional, cita y encuentro tanto por la API propia como por sus lecturas FHIR.

Para correr las mismas pruebas localmente, configura `.env`, carga sus variables en la terminal y asegúrate de tener PostgreSQL iniciado:

```bash
set -a
. ./.env
set +a
docker compose up -d postgres
./mvnw test
```

## Variables en GitHub Actions

En el repositorio, configura valores no sensibles en **Settings → Secrets and variables → Actions → Variables** y credenciales en **Secrets**:

| Nombre | Tipo sugerido | Descripción |
| --- | --- | --- |
| `CONTAINER` | Variable | Nombre del contenedor PostgreSQL (opcional; por defecto `demo-fhir-postgres`). |
| `POSTGRES_DB` | Variable | Nombre de la base de datos. |
| `POSTGRES_USER` | Variable | Usuario de PostgreSQL. |
| `DB_HOST` | Variable | Host de PostgreSQL accesible desde donde corre la aplicación. |
| `DB_PORT` | Variable | Puerto PostgreSQL, normalmente `5432`. |
| `APP_JWT_EXPIRATION_MINUTES` | Variable | Duración de los tokens JWT en minutos. |
| `POSTGRES_PASSWORD` | Secret | Contraseña de PostgreSQL. |
| `APP_JWT_SECRET` | Secret | Clave aleatoria JWT de al menos 32 bytes. |

GitHub Actions no pasa estos valores automáticamente. Decláralos en `env` del job que ejecuta la aplicación o `docker compose`:

```yaml
env:
  CONTAINER: ${{ vars.CONTAINER }}
  POSTGRES_DB: ${{ vars.POSTGRES_DB }}
  POSTGRES_USER: ${{ vars.POSTGRES_USER }}
  POSTGRES_PASSWORD: ${{ secrets.POSTGRES_PASSWORD }}
  DB_HOST: ${{ vars.DB_HOST }}
  DB_PORT: ${{ vars.DB_PORT }}
  APP_JWT_SECRET: ${{ secrets.APP_JWT_SECRET }}
  APP_JWT_EXPIRATION_MINUTES: ${{ vars.APP_JWT_EXPIRATION_MINUTES }}
```

El proceso de la aplicación necesita que el entorno donde se despliegue (por ejemplo, el servicio de hosting o el contenedor) tenga esas variables configuradas. Guardarlas en GitHub solo las pone a disposición de los workflows; no mantiene la aplicación corriendo ni las inyecta por sí solo en un servidor.

Si usas GitHub Actions para ejecutar `docker compose`, el workflow debe proporcionar esas variables al job. `DB_HOST` debe apuntar al host de PostgreSQL visible desde ese job; en una configuración con contenedores de servicio puede ser el nombre del servicio, no `localhost`.
