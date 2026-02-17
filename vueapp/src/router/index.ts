import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";

import LoginView from "../views/LoginView.vue";
import WelcomeView from "../views/WelcomeView.vue";
import DashboardView from "../views/DashboardView.vue";
import FocusModeView from "../views/FocusModeView.vue";

const routes: Array<RouteRecordRaw> = [
  // existing route (teammates)
  {
    path: "/",
    name: "Welcome",
    component: LoginView,
  },

  // Keyshia's new routes
  {
    path: "/welcome",
    name: "WelcomePage",
    component: WelcomeView,
  },
  {
    path: "/dashboard",
    name: "Dashboard",
    component: DashboardView,
  },
  {
    path: "/focus",
    name: "FocusMode",
    component: FocusModeView,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;