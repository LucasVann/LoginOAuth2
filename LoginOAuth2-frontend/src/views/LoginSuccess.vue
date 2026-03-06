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

    // 1. Pedimos el Token usando AXIOS
    const tokenRes = await axios.get(`${apiUrl}/auth/token`, { 
      withCredentials: true 
    });
    
    const token = tokenRes.data?.data?.token;

    if (token) {
      localStorage.setItem('jwt', token);
      
      // 2. Pedimos el Usuario
      const userRes = await axios.get(`${apiUrl}/user/me`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      
      user.value = userRes.data.data;
      
      // 3. Redirigimos al dashboard
      setTimeout(() => router.push('/dashboard'), 2000);
    }
  } catch (error) {
    console.error("Error en el flujo de login:", error);
    // Si falla el token o el usuario, lo mandamos al login
    // router.push('/'); 
  } finally {
    loading.value = false;
  }
});
</script>