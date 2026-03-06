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
    const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';

    // Agregamos un pequeño delay de 500ms para asegurar que la sesión 
    // en el servidor esté lista tras la redirección
    await new Promise(resolve => setTimeout(resolve, 500));

    const tokenRes = await axios.get(`${apiUrl}/auth/token`, { 
      withCredentials: true 
    });
    
    const token = tokenRes.data?.data?.token;

    if (token) {
      localStorage.setItem('jwt', token);
      
      const userRes = await axios.get(`${apiUrl}/user/me`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      
      user.value = userRes.data.data;
      // Redirección inmediata si todo sale bien
      router.push('/dashboard');
    }
  } catch (error) {
    console.error("Detalle del error 401:", error.response?.data);
    // Si da 401, algo falló en la sesión. Reintentamos o mandamos al login.
    // router.push('/login'); 
  } finally {
    loading.value = false;
  }
});
</script>