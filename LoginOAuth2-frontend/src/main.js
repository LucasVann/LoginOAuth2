import { createApp } from 'vue'
import App from './App.vue'
import router from './router' // <--- Importante que la ruta sea correcta
import axios from 'axios';

const app = createApp(App)
app.use(router) // <--- Sin esto, las páginas no cargan
app.mount('#app')

axios.defaults.baseURL = 'http://localhost:8080';
axios.defaults.withCredentials = true; // Para que siempre intente mandar cookies