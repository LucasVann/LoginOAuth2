<template>
  <div class="dashboard">
    <h1>Panel de Control</h1>
    <p>Bienvenido a la zona privada.</p>
    <button @click="logout">Cerrar Sesión</button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();

const logout = () => {
  localStorage.removeItem('jwt'); // Borramos el token
  router.push('/'); // Volvemos al login
};
</script>

<style scoped>
.dashboard {
  padding: 2rem;
  text-align: center;
  font-family: sans-serif;
}
</style>