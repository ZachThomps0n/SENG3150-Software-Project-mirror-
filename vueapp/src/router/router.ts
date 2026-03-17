import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";

import WelcomeView from "../views/WelcomeView.vue";
import LoginView from "../views/LoginView.vue";
import SignupView from "../views/SignupView.vue";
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
import ReflectionHistoryView from "../views/ReflectionHistoryView.vue";
import AboutView from "../views/AboutView.vue";
import PrivacyView from "../views/PrivacyView.vue";
import ContactView from "../views/ContactView.vue";
import ProfileView from "../views/ProfileView.vue";
import SettingsView from "../views/SettingsView.vue";
import HelpView from "../views/HelpView.vue";
import FAQsView from "../views/FAQsView.vue";
import CoursesView from "../views/CoursesView.vue";
import SubjectsView from "../views/SubjectsView.vue";
import SubjectDetailView from "../views/SubjectDetailView.vue";

// routes:

const routes: Array<RouteRecordRaw> = [
  // first landing page
  { path: "/", name: "Home", component: WelcomeView },

  // authentication
  { path: "/login", name: "Login", component: LoginView },
  { path: "/signup", name: "Signup", component: SignupView },

  // main app pages
  { path: "/dashboard", name: "Dashboard", component: DashboardView },
  { path: "/focus", name: "FocusMode", component: FocusModeView },
  { path: "/suggestions", name: "Suggestions", component: SuggestionsView },

  { path: "/plans", name: "Plans", component: PlansView },
  { path: "/plans/:id", name: "PlanDetail", component: PlanDetailView },

  { path: "/sessions/new", name: "NewSession", component: NewSessionView },
  {
    path: "/sessions/:id/edit",
    name: "SessionEdit",
    component: SessionEditView,
  },
  {
    path: "/sessions/:id/summary",
    name: "SessionSummary",
    component: SessionSummaryView,
  },

  { path: "/reflection", name: "Reflection", component: ReflectionView },
  { path: "/reflection/history", name: "reflectionHistory", component: ReflectionHistoryView },

  { path: "/profile", name: "profile", component: ProfileView },
  { path: "/settings", name: "settings", component: SettingsView },
  { path: "/help", name: "help", component: HelpView },
  { path: "/faqs", name: "faqs", component: FAQsView },

  { path: "/files", name: "files", component: CoursesView },
  { path: "/subjects", name: "subjects", component: SubjectsView },
  {
    path: "/subjects/:id",
    name: "subjectDetail",
    component: SubjectDetailView,
  },

  // footer pages
  { path: "/feedback", name: "Feedback", component: FeedbackView },
  { path: "/terms", name: "Terms", component: TermsView },
  { path: "/contact", name: "Contact", component: ContactView },
  { path: "/about", name: "About", component: AboutView },
  { path: "/privacy", name: "Privacy", component: PrivacyView },

  // fallback
  { path: "/:pathMatch(.*)*", redirect: "/" },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
