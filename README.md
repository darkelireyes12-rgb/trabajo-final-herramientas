# FitWeb – Sistema web de gestión para gimnasio

FitWeb permite a los socios inscribirse a un plan (recibiendo su boleta digital), reservar servicios (clases y evaluaciones) y gestionar su perfil; y a los administradores gestionar usuarios, servicios, reservas y ver reportes.

## Arquitectura y stack

```
Angular 21 (SPA)  ──HTTP/JSON + JWT──▶  Spring Boot 4 (REST API)  ──JPA──▶  MySQL
   frontend/                                   demo/                       database/
```

| Capa | Tecnología |
|------|-----------|
| Backend (`demo/`) | Java 21, Spring Boot 4.1.2, Spring Data JPA / Hibernate, Spring Security + OAuth2 Resource Server (JWT HS256), BCrypt, Spring Mail, Swagger (springdoc 2.5.0) |
| Frontend (`frontend/`) | Angular 21.2 (componentes standalone, Signals, sin zone.js), Reactive Forms, HttpClient con `authInterceptor`, `authGuard` / `adminGuard`, SASS |
| Base de datos | MySQL 8 – tablas `tb_plan`, `tb_usuario`, `tb_servicio`, `tb_reserva` |
| Pruebas | JUnit 5 + Mockito |

## Requisitos previos

- JDK 21
- Node.js 20.19+ (o 22.12+) y npm
- MySQL 8 en `localhost:3306`
- (Opcional) Cuenta Gmail con *contraseña de aplicación* para la recuperación de contraseña

## Puesta en marcha en local

### 1. Base de datos
```bash
mysql -u root -p < database/BD_GIMNASIO.sql
```
> El script ejecuta `DROP DATABASE IF EXISTS BD_GIMNASIO`: recrea la base desde cero.

### 2. Backend (puerto 8091)
```bash
cd demo
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
Sin variables de entorno usa `root` / `12345` en `localhost:3306` (ajusta con `DB_USER` y `DB_PASS` si tu MySQL es distinto). Swagger: http://localhost:8091/swagger-ui.html

### 3. Frontend (puerto 4200)
```bash
cd frontend
npm install
npm start                     # ng serve, usa proxy.conf.json -> http://localhost:8091
```
Abre http://localhost:4200

## Variables de entorno (despliegue en la nube)

Ver también `demo/.env.example`.

| Variable | Descripción | Valor por defecto (local) |
|----------|-------------|---------------------------|
| `PORT` | Puerto HTTP (lo inyecta Railway/Render) | `8091` |
| `DB_URL` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/BD_GIMNASIO?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` |
| `DB_USER` | Usuario de MySQL | `root` |
| `DB_PASS` | Contraseña de MySQL | `12345` (solo desarrollo) |
| `JWT_SECRET` | Secreto HS256, mínimo 32 caracteres | valor de desarrollo (¡cámbialo en producción!) |
| `MAIL_USER` | Cuenta Gmail emisora | vacío |
| `MAIL_PASS` | Contraseña de aplicación de Gmail | vacío |
| `CORS_ORIGINS` | Orígenes permitidos, separados por coma, sin `/` final | `http://localhost:4200` |
| `DDL_AUTO` | Estrategia de Hibernate (opcional) | `update` |
| `SHOW_SQL` | Mostrar SQL en logs (opcional) | `true` |

**Frontend:** edita `frontend/src/environments/environment.prod.ts` y reemplaza `apiUrl: 'https://TU-BACKEND-URL'` por la URL pública del backend.

## Endpoints principales

| Método | Ruta | Acceso | Descripción |
|--------|------|--------|-------------|
| POST | `/api/auth/inscripcion` | Público | Registro de socio |
| POST | `/api/auth/login` | Público | Devuelve el JWT |
| GET | `/api/auth/me` | Autenticado | Datos del usuario en sesión |
| POST | `/api/auth/recuperar/{solicitar,validar,cambiar}` | Público | Recuperación de contraseña por correo |
| PUT | `/api/auth/perfil` | Autenticado | Actualizar teléfono, peso y talla |
| PUT | `/api/auth/clave` | Autenticado | Cambiar contraseña (pide la clave actual) |
| PUT | `/api/auth/plan` | Autenticado | Cambiar de plan y/o sede (o elegir plan si no tiene) |
| DELETE | `/api/auth/plan` | Autenticado | Dar de baja la membresía |
| GET | `/api/planes` | Público | Lista de planes |
| GET | `/api/servicios?buscar=` | Público | Lista/búsqueda de servicios |
| POST | `/api/reservas` | Autenticado con plan activo | Crear reserva |
| GET | `/api/reservas/mias` | Autenticado | Mis reservas |
| PUT | `/api/reservas/{id}/cancelar` | Autenticado | Cancelar reserva propia |
| GET / PUT / DELETE | `/api/admin/usuarios[/{id}]` | ADMIN | Listar, editar y eliminar usuarios |
| POST / PUT / DELETE | `/api/admin/servicios[/{id}]` | ADMIN | CRUD de servicios |
| GET | `/api/admin/reservas` | ADMIN | Todas las reservas |
| GET | `/api/admin/reportes` | ADMIN | Reporte de usuarios y reservas |

## Pruebas

```bash
# Backend: pruebas unitarias (JUnit 5 + Mockito, no requieren MySQL)
cd demo && ./mvnw test        # Windows: mvnw.cmd test

# Frontend: build de producción
cd frontend && npm run build  # equivalente a: ng build
```

## Credenciales de prueba

Todos los usuarios del script SQL usan la clave **`123456`**.

| Rol | Correo |
|-----|--------|
| Administrador | `admin1@fitweb.com` |
| Socio | `vramirez.dev@gmail.com` |

## Despliegue

- **Backend:** `demo/Dockerfile` (multi-stage, Temurin 21). En Railway/Render apunta el *root directory* a `demo/`.
- **Frontend:** Vercel con `frontend/vercel.json` (fallback de rutas a `index.html`).
