import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import axios from 'axios';


const app = createApp(App)
app.use(router)
app.mount('#app')


const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
axios.defaults.baseURL = apiUrl;
axios.defaults.withCredentials = true;

