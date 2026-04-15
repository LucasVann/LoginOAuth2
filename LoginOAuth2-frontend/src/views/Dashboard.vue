<template>
  <div class="auth-callback-container">
    <div class="card">
      <div class="auth-header">
        <div class="logo-container">
          <div class="logo">B</div>
          <div v-if="loading" class="pulse-ring"></div>
        </div>
        <h2 class="title">{{ user ? '¡Sesión Iniciada!' : 'Verificando Identidad' }}</h2>
      </div>
      
      <div class="status-section">
        <div class="status-badge" :class="{ 'status-error': error }">
          <span class="dot" :class="{ 'dot-spinning': loading }"></span>
          {{ status }}
        </div>
        
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: progress + '%' }"></div>
        </div>
      </div>

      <transition name="slide-up">
        <div v-if="user" class="user-data-card">
          <div class="data-row">
            <span class="label">Usuario</span>
            <span class="value">{{ user.username }}</span>
          </div>
          <div class="data-row">
            <span class="label">Email</span>
            <span class="value">{{ user.email }}</span>
          </div>
        </div>
      </transition>

      <div class="actions">
        <button @click="logout" class="btn-logout">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>
          Cerrar Sesión
        </button>
      </div>

      <div class="tech-details">
        <p>Intentos: <span class="code">{{ attempts }} / {{ MAX_ATTEMPTS }}</span></p>
      </div>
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
const error = ref(false);
const status = ref('Conectando...');
const progress = ref(10);
const attempts = ref(0);
const MAX_ATTEMPTS = 3;
let isCancelled = false; // Flag para evitar redirecciones si el usuario cancela

const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const logout = () => {
  isCancelled = true;
  localStorage.removeItem('jwt'); // Limpiamos el token
  router.push('/'); // Volvemos al inicio
};

const fetchToken = async () => {
  if (isCancelled) return null;
  try {
    progress.value = 30 + (attempts.value * 10);
    const response = await axios.get(`${apiUrl}/api/auth/local/token`, { 
      withCredentials: true 
    });
    return response.data?.data?.token;
  } catch (err) {
    if (err.response?.status === 401 && attempts.value < MAX_ATTEMPTS && !isCancelled) {
      attempts.value++;
      status.value = `Reintentando (${attempts.value}/${MAX_ATTEMPTS})...`;
      await new Promise(resolve => setTimeout(resolve, 1000));
      return fetchToken();
    }
    throw err;
  }
};

onMounted(async () => {
  try {
    const token = await fetchToken();
    if (token && !isCancelled) {
      localStorage.setItem('jwt', token);
      progress.value = 70;
      status.value = 'Obteniendo perfil...';

      const userRes = await axios.get(`${apiUrl}/api/user/me`, {
        headers: { Authorization: `Bearer ${token}` }
      });

      if (!isCancelled) {
        user.value = userRes.data.data;
        progress.value = 100;
        status.value = '¡Acceso listo!';
        setTimeout(() => { if(!isCancelled) router.push('/dashboard') }, 1800);
      }
    }
  } catch (err) {
    if (!isCancelled) {
      error.value = true;
      status.value = 'Error de conexión';
      setTimeout(logout, 3000);
    }
  } finally {
    if (!isCancelled) loading.value = false;
  }
});
</script>

<style scoped>
.auth-callback-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  font-family: 'Inter', sans-serif;
}

.card {
  background: #fff;
  border-radius: 20px;
  padding: 2.5rem;
  width: 100%;
  max-width: 380px;
  box-shadow: 0 15px 35px rgba(0,0,0,0.05);
  text-align: center;
}

.logo {
  width: 56px; height: 56px; background: #1a2b4b; color: #e8c547;
  border-radius: 14px; display: flex; align-items: center;
  justify-content: center; font-size: 24px; font-weight: 800;
  margin: 0 auto 1rem; position: relative; z-index: 2;
}

.title { color: #1a2b4b; font-size: 20px; font-weight: 700; margin-bottom: 1.5rem; }

.status-badge {
  display: inline-flex; align-items: center; gap: 8px;
  background: #f1f5f9; padding: 6px 14px; border-radius: 50px;
  font-size: 13px; color: #64748b; font-weight: 600; margin-bottom: 1rem;
}

.progress-bar { height: 4px; background: #f1f5f9; border-radius: 10px; overflow: hidden; margin-bottom: 2rem; }
.progress-fill { height: 100%; background: #1a2b4b; transition: width 0.4s ease; }

.user-data-card {
  background: #f8fafc; border: 1px solid #f1f5f9;
  border-radius: 12px; padding: 1rem; margin-bottom: 1.5rem; text-align: left;
}

.data-row { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 4px; }
.label { color: #94a3b8; }
.value { color: #1e293b; font-weight: 600; }

.actions { margin-top: 1rem; }

.btn-logout {
  display: inline-flex; align-items: center; gap: 8px;
  background: transparent; border: 1.5px solid #e2e8f0;
  color: #64748b; padding: 10px 20px; border-radius: 10px;
  font-size: 14px; font-weight: 600; cursor: pointer;
  transition: all 0.2s;
}

.btn-logout:hover { background: #fff5f5; color: #e53e3e; border-color: #feb2b2; }

.tech-details { margin-top: 1.5rem; font-size: 11px; color: #cbd5e1; }
.code { font-family: monospace; color: #64748b; }

@keyframes spin { to { transform: rotate(360deg); } }
.dot-spinning { animation: blink 1s infinite; background: #1a2b4b; }
@keyframes blink { 0%, 100% { opacity: 1; } 50% { opacity: 0.3; } }
</style>