import { createApp } from "vue";
import { createPinia } from "pinia";
import router from "./router/router";
import "./assets/style.scss";
import App from "./App.vue";

import "bootstrap/dist/css/bootstrap-grid.min.css";

const pinia = createPinia();
const app = createApp(App);

app.use(pinia);
app.use(router);
app.mount("#app");

// createApp(App).mount('#app')
