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
  const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
  let attempts = 0;
  const maxAttempts = 3;

  const fetchToken = async () => {
    try {
      const response = await axios.get(`${apiUrl}/auth/token`, { withCredentials: true });
      return response.data?.data?.token;
    } catch (err) {
      // Si es 401 y nos quedan intentos, esperamos y reintentamos
      if (err.response?.status === 401 && attempts < maxAttempts) {
        attempts++;
        console.warn(`Intento ${attempts} fallido. Reintentando en 1s...`);
        await new Promise(resolve => setTimeout(resolve, 1000));
        return fetchToken();
      }
      throw err;
    }
  };

  try {
    const token = await fetchToken();

    if (token) {
      localStorage.setItem('jwt', token);
      
      const userRes = await axios.get(`${apiUrl}/user/me`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      
      user.value = userRes.data.data;
      router.push('/dashboard');
    }
  } catch (error) {
    console.error("Error final en el flujo de login:", error.response?.data || error.message);
    // router.push('/login'); 
  } finally {
    loading.value = false;
  }
});
</script>