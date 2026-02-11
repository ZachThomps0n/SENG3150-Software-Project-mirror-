import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";

import LoginView from "../views/LoginView.vue";
import WelcomeView from "../views/WelcomeView.vue";
import DashboardView from "../views/DashboardView.vue";
import FocusModeView from "../views/FocusModeView.vue";
import FeedbackView from "../views/FeedbackView.vue";
import TermsView from "../views/TermsView.vue";
import SuggestionsView from "../views/SuggestionsView.vue";
import PlansView from "../views/PlansView.vue";
import PlanDetailView from "../views/PlanDetailView.vue";
import NewSessionView from "../views/NewSessionView.vue";
import SessionEditView from "../views/SessionEditView.vue";
import SessionSummaryView from "../views/SessionSummaryView.vue";
import ReflectionView from "../views/ReflectionView.vue";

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

  { path: "/feedback", name: "Feedback", component: FeedbackView },

  { path: "/terms", name: "Terms", component: TermsView },
<<<<<<< HEAD
=======

  { path: "/suggestions", name: "Suggestions", component: SuggestionsView },

  {
    path: "/plans", name: "plans", component: PlansView,
  },

  {
    path: "/plans/:id", name: "planDetail", component: PlanDetailView,
  },
  {
    path: "/sessions/new", name: "newSession", component: NewSessionView,
  },
  {
    path: "/sessions/:id/edit", name: "sessionEdit", component: SessionEditView,
  },

  {
    path: "/sessions/:id/summary", name: "sessionSummary", component: SessionSummaryView,
  },

{ path: "/reflection", name: "reflection", component: ReflectionView },
  
>>>>>>> 3750720 (Add reflection, plans, session views and routing)
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
