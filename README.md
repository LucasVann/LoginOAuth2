# LoginOAuth2 - Fullstack Project

Este proyecto es un sistema de autenticación completo que utiliza **Java 17 con Spring Security** en el backend y **Vue 3** en el frontend.

## 🚀 Estructura del Proyecto
* **LoginOAtuh2-backend/**: API REST con Spring Boot, JWT y OAuth2 (Google/GitHub).
* **LoginOAuth2-frontend/**: Interfaz de usuario moderna con Vue.js y Axios.

## 🛠️ Instalación Rápida
1. **Backend**:
   - Entrar en `LoginOAtuh2-backend/` y ejecutar `./mvnw spring-boot:run`.
2. **Frontend**:
   - Entrar en `LoginOAuth2-frontend/`, ejecutar `npm install` y luego `npm run dev`.

## 🌐 Variables de entorno (Railway)

### Backend (servicio Spring Boot)
Configurar en Railway:
- `PORT` (Railway lo setea automáticamente)
- `JDBC_DATABASE_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `GOOGLE_CLIENT_ID`
- `GOOGLE_CLIENT_SECRET`
- `FRONTEND_URL` (ej: `https://tu-frontend.railway.app`)
- `ALLOWED_ORIGINS` (ej: `https://tu-frontend.railway.app` o múltiples separadas por coma)

### Frontend (servicio Vue)
Configurar en Railway:
- `VITE_API_URL` (ej: `https://tu-backend.railway.app`)
- `VITE_APP_URL` (ej: `https://tu-frontend.railway.app`)

## 🔐 Características
* Login manual con JWT.
* Registro de usuarios con validaciones.
* Login social con OAuth2.
