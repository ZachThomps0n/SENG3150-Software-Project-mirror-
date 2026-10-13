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
store.reloadFromLocalStorage();

axios.interceptors.request.use((config) => {
  const token = store.userToken;
  const url = config.url || "";

  if (url.includes("amazonaws.com")) return config;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axios.interceptors.response.use(
  (response) => response,
  (error) => {
    const isAuthRequest = error.config?.url?.includes("/auth/google");

    if (
      error.response &&
      (error.response.status === 401 || error.response.status === 403) &&
      !isAuthRequest
    ) {
      console.warn("Token expired or invalid. Logging out");

      localStorage.removeItem("studybuddy_user");

      store.userToken = "";
      store.userID = -1;

      window.location.href = "/login";
    }

    return Promise.reject(error);
  },
);

app.mount("#app");
