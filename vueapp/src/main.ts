import { createApp } from "vue";
import { createPinia } from "pinia";
import router from "./router/router";
import "./assets/style.scss";
import App from "./App.vue";

import "bootstrap/dist/css/bootstrap.min.css";
import { useStore } from "./store/store";

const pinia = createPinia();
const app = createApp(App);

app.use(pinia);

const store = useStore();
store.fetchDashConfig();
store.fetchUserFiles();

app.use(router);
app.mount("#app");
