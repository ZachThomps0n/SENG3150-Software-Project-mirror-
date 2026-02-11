import { createRouter, createWebHistory } from "vue-router";
import WelcomeView from "../views/WelcomeView.vue";
import DashboardView from "../views/DashboardView.vue";

const routes = [
  { path: "/", name: "Welcome", component: WelcomeView },
  { path: "/dashboard", name: "Dashboard", component: DashboardView },
];

export default createRouter({
  history: createWebHistory(),
  routes,
});