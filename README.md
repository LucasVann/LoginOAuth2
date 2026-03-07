🚀 Fullstack Auth System | Spring Boot & Vue.js
Este proyecto es una implementación profesional de un sistema de autenticación que combina OAuth 2.0 (Google) y JWT (JSON Web Tokens). Está diseñado para demostrar el manejo seguro de identidades y la persistencia de datos en aplicaciones modernas desacopladas.

🔗 Demo en Vivo
Puedes probar la aplicación funcionando en tiempo real a través de los siguientes enlaces:

🌐 Frontend: https://loginoauth2-frontend-production.up.railway.app

⚙️ Backend API: https://loginoauth2-backend-production.up.railway.app

Instrucciones de prueba: Simplemente haz clic en "Iniciar sesión con Google" en el frontend. El sistema creará automáticamente tu perfil en la base de datos y te redirigirá a un panel privado.

🛠️ Tecnologías y Arquitectura
El proyecto utiliza un stack moderno enfocado en la seguridad y la escalabilidad:

Backend
Java 17 & Spring Boot 3: Framework principal para la lógica de negocio.

Spring Security & OAuth2 Client: Gestión integral de la autenticación social.

JWT (JSON Web Token): Implementación de seguridad stateless para la comunicación con el frontend.

MySQL & Spring Data JPA: Almacenamiento persistente de perfiles de usuario.

Frontend
Vue.js 3 (Composition API): Interfaz de usuario reactiva y eficiente.

Axios: Cliente HTTP configurado para el manejo de sesiones seguras (withCredentials).

Infraestructura (Cloud)
Railway: Despliegue automatizado y gestión de variables de entorno.

Seguridad Web: Configuración avanzada de CORS y políticas de Cookies (SameSite: None) para producción.

💡 Desafíos Técnicos Destacados
Para este despliegue, resolví retos críticos que demuestran mi conocimiento en arquitectura web:

Intercambio de Sesión por Token: Implementé un flujo donde la sesión inicial de Google se transforma en un JWT seguro, permitiendo que el frontend sea totalmente independiente del backend.

Seguridad Cross-Domain: Configuré el backend para que el navegador acepte cookies entre dominios distintos en la nube, manejando los atributos Secure y SameSite necesarios para el protocolo HTTPS.

Persistencia Transparente: El sistema realiza un "Just-in-Time Provisioning", registrando al usuario en la base de datos local al momento de su primer ingreso vía Google.

📂 Organización del Código
/config: Seguridad, filtros de JWT y políticas de CORS.

/security: Handlers de éxito/fallo y lógica de generación de tokens.

/service: Lógica de negocio y gestión de usuarios.

/controller: Endpoints REST para autenticación y recursos protegidos.

Desarrollado por Lucas Ingeniero de Software con enfoque en Backend y Seguridad.
