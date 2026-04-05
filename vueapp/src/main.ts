import { createApp } from "vue";
import { createPinia } from "pinia";
import router from "./router/router";
import "./assets/style.scss";
import App from "./App.vue";

import "bootstrap/dist/css/bootstrap.min.css";
import { useStore } from "./store/store";
import axios from "axios";

const pinia = createPinia();
const app = createApp(App);

app.use(pinia);
app.use(router);

const store = useStore();

axios.interceptors.request.use((config) => {
  const token = store.userToken;
  console.log("tokjen on request", token);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// store.fetchDashConfig();
// store.fetchUserFiles();

app.mount("#app");
