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

const router = useRouter();
const user = ref(null);
const loading = ref(true);

onMounted(async () => {
  try {
    // 1. Pedimos el Token
    const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
    const res = await fetch(`${apiUrl}/auth/token`, { credentials: 'include' });
    const tokenData = await res.json();
    const token = tokenData?.data?.token;

    const res = await axios.get('/auth/token', { withCredentials: true });
    const token = res.data.data.token;

    
    if (token) {
      localStorage.setItem('jwt', token);
      
      // 2. Pedimos el Usuario (Aquí es donde te da el 404)
      const userRes = await fetch(`${apiUrl}/user/me`, {
        headers: { Authorization: `Bearer ${token}` },
        credentials: 'include'

      const userRes = await axios.get('/user/me', {
        headers: { Authorization: `Bearer ${token}` }

      });
      const userData = await userRes.json();
      user.value = userData.data;
      
      setTimeout(() => router.push('/dashboard'), 5000);
    }
  } catch (error) {
    console.error("Error en el flujo de login:", error);
  } finally {
    loading.value = false;
  }
});
</script>