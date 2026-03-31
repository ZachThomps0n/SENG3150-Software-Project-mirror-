import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";

import WelcomeView from "../views/WelcomeView.vue";
import LoginView from "../views/LoginView.vue";
import SignupView from "../views/SignupView.vue";
import DashboardView from "../views/DashboardView.vue";
import FocusModeView from "../views/FocusModeView.vue";
import FocusLandingView from "../views/FocusLandingView.vue";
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

const routes: Array<RouteRecordRaw> = [
  // public pages
  { path: "/", name: "Home", component: WelcomeView },
  { path: "/login", name: "Login", component: LoginView },
  { path: "/signup", name: "Signup", component: SignupView },

  // protected app pages
<<<<<<< HEAD
  {path: "/dashboard", name: "Dashboard", component: DashboardView, meta: { requiresAuth: true },},
  {path: "/focus/:id", name: "FocusMode", component: FocusModeView, meta: { requiresAuth: true },},
  {path: "/focus", name: "FocusLanding",component: FocusLandingView, meta: { requiresAuth: true },},
  {path: "/suggestions", name: "Suggestions", component: SuggestionsView, meta: { requiresAuth: true },},
  {path: "/plans", name: "Plans", component: PlansView, meta: { requiresAuth: true },},
  {path: "/plans/:id",name: "PlanDetail", component: PlanDetailView, meta: { requiresAuth: true },},
  {path: "/sessions/new", name: "NewSession", component: NewSessionView, meta: { requiresAuth: true },},
  {path: "/sessions/:id/edit", name: "SessionEdit", component: SessionEditView, meta: { requiresAuth: true },},
  {path: "/sessions/:id/summary",name: "SessionSummary", component: SessionSummaryView, meta: { requiresAuth: true },},
  {path: "/reflection", name: "Reflection", component: ReflectionView, meta: { requiresAuth: true },},
  {path: "/reflection/history",name: "ReflectionHistory",component: ReflectionHistoryView,meta: { requiresAuth: true },},
  {path: "/profile",name: "Profile",component: ProfileView,meta: { requiresAuth: true },},
  {path: "/settings",name: "Settings",component: SettingsView, meta: { requiresAuth: true },},
  {path: "/help",name: "Help",component: HelpView,meta: { requiresAuth: true },},
  {path: "/faqs",name: "FAQs",component: FAQsView,meta: { requiresAuth: true },},
  {path: "/files",name: "Files", component: CoursesView, meta: { requiresAuth: true },},
  {path: "/subjects",name: "Subjects",component: SubjectsView,meta: { requiresAuth: true },},
  {path: "/subjects/:id",name: "SubjectDetail",component: SubjectDetailView,meta: { requiresAuth: true },},
=======
  {
    path: "/dashboard",
    name: "Dashboard",
    component: DashboardView,
    meta: { requiresAuth: true },
  },
  {
    path: "/focus",
    name: "FocusMode",
    component: FocusModeView,
    meta: { requiresAuth: true },
  },
  {
    path: "/suggestions",
    name: "Suggestions",
    component: SuggestionsView,
    meta: { requiresAuth: true },
  },
  {
    path: "/plans",
    name: "Plans",
    component: PlansView,
    meta: { requiresAuth: true },
  },
  {
    path: "/plans/:id",
    name: "PlanDetail",
    component: PlanDetailView,
    meta: { requiresAuth: true },
  },
  {
    path: "/sessions/new",
    name: "NewSession",
    component: NewSessionView,
    meta: { requiresAuth: true },
  },
  {
    path: "/sessions/edit",
    name: "SessionEdit",
    component: SessionEditView,
    meta: { requiresAuth: true },
  },
  {
    path: "/sessions/:id/summary",
    name: "SessionSummary",
    component: SessionSummaryView,
    meta: { requiresAuth: true },
  },
  {
    path: "/reflection",
    name: "Reflection",
    component: ReflectionView,
    meta: { requiresAuth: true },
  },
  {
    path: "/reflection/history",
    name: "ReflectionHistory",
    component: ReflectionHistoryView,
    meta: { requiresAuth: true },
  },
  {
    path: "/profile",
    name: "Profile",
    component: ProfileView,
    meta: { requiresAuth: true },
  },
  {
    path: "/settings",
    name: "Settings",
    component: SettingsView,
    meta: { requiresAuth: true },
  },
  {
    path: "/help",
    name: "Help",
    component: HelpView,
    meta: { requiresAuth: true },
  },
  {
    path: "/faqs",
    name: "FAQs",
    component: FAQsView,
    meta: { requiresAuth: true },
  },
  {
    path: "/files",
    name: "Files",
    component: CoursesView,
    meta: { requiresAuth: true },
  },
  {
    path: "/subjects",
    name: "Subjects",
    component: SubjectsView,
    meta: { requiresAuth: true },
  },
  {
    path: "/subjects/:id",
    name: "SubjectDetail",
    component: SubjectDetailView,
    meta: { requiresAuth: true },
  },
>>>>>>> 08060e9 (Handle edit draft session from AI response, not by web server request for sessions)

  // footer / public info pages
  { path: "/feedback", name: "Feedback", component: FeedbackView },
  { path: "/terms", name: "Terms", component: TermsView },
  { path: "/contact", name: "Contact", component: ContactView },
  { path: "/about", name: "About", component: AboutView },
  { path: "/privacy", name: "Privacy", component: PrivacyView },

  // fallback
  { path: "/:pathMatch(.*)*", redirect: "/" },
];

const router = createRouter({history: createWebHistory(),routes,});

function isAuthenticated() {return !!localStorage.getItem("studybuddy_user");}

router.beforeEach((to, from, next) => {
  const loggedIn = isAuthenticated();

  if (to.meta.requiresAuth && !loggedIn) {
    localStorage.setItem(
      "studybuddy_notice",
      "Please log in to access this page.",
    );
    next("/login");
    return;
  }

  if ((to.path === "/login" || to.path === "/signup") && loggedIn) {
    next("/dashboard");
    return;
  }

  next();
});

export default router;
