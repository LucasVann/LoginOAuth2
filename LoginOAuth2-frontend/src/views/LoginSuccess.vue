<template>
  <div>
    <h2>Procesando inicio de sesión...</h2>
    <div v-if="loading" class="spinner"></div>
    <div v-else-if="user">
      <h3>¡Bienvenido {{ user.username }}!</h3>
      <p>Redirigiendo al panel...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const user = ref(null);
const loading = ref(true);

onMounted(async () => {
  try {
    // 1. Pedimos el Token
    const res = await axios.get('http://localhost:8080/auth/token', { withCredentials: true });
    const token = res.data.data.token;
    
    if (token) {
      localStorage.setItem('jwt', token);
      
      // 2. Pedimos el Usuario (Aquí es donde te da el 404)
      const userRes = await axios.get('http://localhost:8080/user/me', {
        headers: { Authorization: `Bearer ${token}` }
      });
      user.value = userRes.data.data;
      
      setTimeout(() => router.push('/dashboard'), 5000);
    }
  } catch (error) {
    console.error("Error en el flujo de login:", error);
  } finally {
    loading.value = false;
  }
});
</script>