import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue'; // Tu login actual
import LoginSuccess from '../views/LoginSuccess.vue';
import RegisterView from '../views/RegisterView.vue';

const routes = [
  { path: '/', component: LoginView },
  { path: '/login-success', component: LoginSuccess },
  { path: '/register', component: RegisterView },
  { path: '/dashboard', component: () => import('../views/Dashboard.vue') } // Carga perezosa
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;