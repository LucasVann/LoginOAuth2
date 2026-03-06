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


## 🚂 Railway (importante para error de Railpack)
Si desplegás el repo completo en la raíz, Railway ve un **monorepo** y puede fallar con:
`Railpack could not determine how to build the app`.

### Solución correcta
Creá **2 servicios** en Railway dentro del mismo proyecto:

1. **Servicio backend** (Spring Boot)
   - Root Directory: `LoginOAtuh2-backend`
   - Build Command: `./mvnw -DskipTests package`
   - Start Command: `java -jar target/*.jar`

2. **Servicio frontend** (Vue)
   - Root Directory: `LoginOAuth2-frontend`
   - Build Command: `npm ci && npm run build`
   - Start Command: `npm run preview -- --host 0.0.0.0 --port $PORT`

> No uses el nombre del repo para armar URLs. Usá los dominios públicos que Railway asigna a cada servicio.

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


## 🧯 Troubleshooting Railway

### Error frontend: `Rollup failed to resolve import "axios" from "/app/src/main.js"`
Si ves ese error, Railway está construyendo una versión vieja del código o un servicio apuntando a otra rama/commit.
En la versión actual el frontend ya no importa Axios en `src/main.js` y usa `fetch`.

Checklist:
- Verificá que el servicio frontend apunte al repo/rama correctos.
- Verificá `Root Directory = LoginOAuth2-frontend`.
- Hacé redeploy del último commit.

### Error backend: `Driver ... does not accept jdbcUrl, mysql://...`
Ese error aparece cuando se pasa `mysql://...` donde Java espera `jdbc:mysql://...`.

La app ahora soporta ambos formatos:
- `JDBC_DATABASE_URL=jdbc:mysql://...`
- o `MYSQL_URL=mysql://...` (se transforma automáticamente a `jdbc:mysql://...`).

También soporta credenciales por:
- `DB_USERNAME` / `DB_PASSWORD`
- o `MYSQLUSER` / `MYSQLPASSWORD`.
