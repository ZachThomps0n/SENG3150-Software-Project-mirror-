import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";

const routes: Array<RouteRecordRaw> = [
  //   {
  //     path: "/",
  //     name: "Welcome",
  //     component: Welcome,
  //   },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
