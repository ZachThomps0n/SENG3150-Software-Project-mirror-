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
  console.log("token on request", token);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axios.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response &&
      (error.response.status === 401 || error.response.status === 403)
    ) {
      console.warn("Token expired or invalid. Logging out");

      localStorage.removeItem("studybuddy_user");

      store.userToken = "";
      store.userID = -1;

      window.location.href = "/login";
    }
  },
);

app.mount("#app");
