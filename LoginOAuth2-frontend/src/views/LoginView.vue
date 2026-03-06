<template>
  <div class="login-page">
    <div class="login-card">
      <h2>Bienvenido</h2>
      <p>Ingresa tus credenciales o usa tus redes sociales</p>

      <form @submit.prevent="handleClassicLogin" class="classic-form">
        <div class="input-group">
          <label>Usuario / Email</label>
          <input v-model="form.username" type="text" placeholder="Ej: lucas123" required />
        </div>
        <div class="input-group">
          <label>Contraseña</label>
          <input v-model="form.password" type="password" placeholder="••••••••" required />
        </div>
        <button type="submit" class="btn-primary">Iniciar Sesión</button>
      </form>

      <div class="divider"><span>O también</span></div>

      <div class="social-buttons">
        <button @click="loginWith('google')" class="btn-social google">
          <img src="https://authjs.dev/img/providers/google.svg" alt="Google" width="20">
          Google
        </button>
        <button @click="loginWith('github')" class="btn-social github">
          <img src="https://authjs.dev/img/providers/github.svg" alt="GitHub" width="20">
          GitHub
        </button>
      </div>

      <div class="footer">
        <span>¿No tienes cuenta?</span>
        <button @click="goToRegister" class="btn-link">Regístrate aquí</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const form = ref({
  username: '',
  password: ''
});

// Lógica para Login con Usuario/Password
const handleClassicLogin = async () => {
  try {

    // 1. Enviamos JSON al backend
    const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
    const response = await fetch(`${apiUrl}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({
        email: form.value.username,

    // 1. Enviamos el objeto plano. Axios le pone automáticamente Content-Type: application/json
    const response = await axios.post('/auth/login', {
        email: form.value.username, // Asegurate que la llave coincida con el DTO (email)

        password: form.value.password
      })
    });

    const responseData = await response.json();

    if (response.ok && responseData.success) {
      alert("¡Login exitoso!");
      // Guardamos el token si tu backend lo devuelve
      if(responseData?.data?.token) {
          localStorage.setItem('token', responseData.data.token);
      }
      window.location.href = '/dashboard'; 
    }
  } catch (error) {
    // Usamos tu estructura de errores segura
    alert(error?.message || 'Usuario o contraseña incorrectos');
  }
};

// Lógica para OAuth2 (Redirige al Backend de Spring)
const loginWith = (provider) => {
  const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
  window.location.href = `${apiUrl}/oauth2/authorization/${provider}`;
};

const goToRegister = () => {
  const appUrl = import.meta.env.VITE_APP_URL || window.location.origin;
  window.location.href = `${appUrl}/register`;
};
</script>

<style scoped>
/* Pegamos exactamente los mismos estilos que tenías */
.login-page {
  display: flex; justify-content: center; align-items: center;
  min-height: 100vh; background: #f4f7f6; font-family: 'Segoe UI', sans-serif;
}
.login-card {
  background: white; padding: 2rem; border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.05); width: 100%; max-width: 400px; text-align: center;
}
.classic-form { margin-top: 1.5rem; text-align: left; }
.input-group { margin-bottom: 1rem; }
.input-group label { display: block; margin-bottom: 5px; font-weight: 600; font-size: 0.9rem; }
.input-group input {
  width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 6px; box-sizing: border-box;
}
.btn-primary {
  width: 100%; padding: 12px; background: #2c3e50; color: white;
  border: none; border-radius: 6px; cursor: pointer; font-weight: bold; margin-top: 0.5rem;
}
.divider { margin: 1.5rem 0; border-bottom: 1px solid #eee; position: relative; }
.divider span {
  position: absolute; top: -10px; left: 50%; transform: translateX(-50%);
  background: white; padding: 0 10px; color: #999; font-size: 0.8rem;
}
.social-buttons { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.btn-social {
  display: flex; align-items: center; justify-content: center; gap: 8px;
  padding: 10px; border: 1px solid #ddd; border-radius: 6px; cursor: pointer;
  background: white; font-weight: 500;
}
.btn-social:hover { background: #f9f9f9; }
.footer { margin-top: 1.5rem; font-size: 0.9rem; }
.btn-link {
  background: none; border: none; color: #42b983; cursor: pointer; font-weight: bold; text-decoration: underline;
}
</style>