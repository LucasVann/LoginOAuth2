<template>
  <div class="register-card">
    <h2>Crear Cuenta Nueva</h2>
    <form @submit.prevent="handleRegister">
      <div class="form-group">
        <label>Nombre:</label>
        <input v-model="form.firstName" type="text" required placeholder="Tu nombre" />
      </div>

      <div class="form-group">
        <label>Apellido:</label>
        <input v-model="form.lastName" type="text" required placeholder="Tu apellido" />
      </div>

      <div class="form-group">
        <label>Fecha de Nacimiento:</label>
        <input v-model="form.birthDate" type="date" required />
      </div>

      <hr />

      <div class="form-group">
        <label>Username:</label>
        <input v-model="form.username" type="text" required placeholder="Nombre de usuario" />
      </div>

      <div class="form-group">
        <label>Email:</label>
        <input v-model="form.email" type="email" required placeholder="correo@ejemplo.com" />
      </div>

      <div class="form-group">
        <label>Password:</label>
        <input v-model="form.password" type="password" required placeholder="Mínimo 6 caracteres" />
      </div>

      <button type="submit" :disabled="loading || !isFormValid" class="btn-register">
  {{ loading ? 'Registrando...' : 'Registrarse' }}
</button>
    </form>
    
    <p class="login-link">¿Ya tienes cuenta? <router-link to="/">Inicia sesión</router-link></p>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const loading = ref(false);
const errors = ref({ username: '' }); // <--- AGREGAR ESTO

const form = ref({
  firstName: '',
  lastName: '',
  birthDate: '', // HTML5 input date devuelve "YYYY-MM-DD" que encaja con LocalDate
  username: '',
  email: '',
  password: ''
});

// Validación en tiempo real (Frontend)
const validateUsername = () => {
  if (form.value.username.length < 4) {
    errors.value.username = 'El nombre de usuario es muy corto.';
  } else {
    errors.value.username = '';
  }
};

// Propiedad computada para habilitar/deshabilitar el botón
const isFormValid = computed(() => {
  return form.value.username.length >= 4 && 
         form.value.password.length >= 8 &&
         form.value.email.includes('@');
});

const handleRegister = async () => {
  loading.value = true;
  try {
    const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';

    // 1. Usamos solo Axios (eliminamos el fetch duplicado)
    // Pasamos form.value directamente, Axios lo convierte a JSON solo
    const response = await axios.post(`${apiUrl}/api/auth/local/register`, form.value);
    
    // 2. Axios guarda la respuesta del servidor en .data
    const data = response.data;

    // 3. Verificamos tu boolean 'success' del DTO de Spring
    // En Axios, si llega aquí es porque el status es 2xx
    if (data.success) {
      alert(data.message || "¡Registro exitoso!");
      router.push('/'); 
    } else {
      alert(data.message || "Error en el registro");
    }

  } catch (error) {
    // 4. Capturamos el error del GlobalExceptionHandler de Spring
    // Spring suele mandar el error en error.response.data
    const apiError = error.response?.data?.message || "Error al registrar usuario";
    alert(apiError);
    console.error("Error original:", error);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.register-card { max-width: 450px; margin: 2rem auto; padding: 2rem; box-shadow: 0 4px 10px rgba(0,0,0,0.1); border-radius: 12px; font-family: sans-serif; }
.form-group { margin-bottom: 1.2rem; display: flex; flex-direction: column; }
label { margin-bottom: 0.4rem; font-weight: bold; font-size: 0.9rem; }
input { padding: 0.6rem; border: 1px solid #ccc; border-radius: 4px; }
.btn-register { width: 100%; padding: 0.8rem; background: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; font-weight: bold; }
.btn-register:hover { background: #0056b3; }
.btn-register:disabled { background: #ccc; }
hr { border: 0; border-top: 1px solid #eee; margin: 1.5rem 0; }
.login-link { text-align: center; margin-top: 1rem; font-size: 0.85rem; }
</style>