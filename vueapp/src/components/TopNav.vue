<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "../store/store";

// This file handles the top navigation bar that appears on all pages after logging in.

const router = useRouter();

const menuOpen = ref(false);
const menuEl = ref<HTMLElement | null>(null);

const user = ref<any>(null);

const store = useStore();

function loadUser() {
  const raw = localStorage.getItem("studybuddy_user");
  user.value = raw ? JSON.parse(raw) : null;
}

onMounted(() => {
  loadUser();

  // updates when login/logout happens
  window.addEventListener("storage", loadUser);
});

const fullName = computed(() => {
  if (!user.value) return "User";
  return `${user.value.firstName ?? ""} ${user.value.lastName ?? ""}`.trim();
});

const initials = computed(() => {
  if (!fullName.value) return "U";

  return fullName.value
    .split(" ")
    .map((p) => p[0])
    .join("")
    .toUpperCase();
});

function toggleMenu() {
  menuOpen.value = !menuOpen.value;
}

function closeMenu() {
  menuOpen.value = false;
}

function onDocClick(e: MouseEvent) {
  if (!menuOpen.value) return;
  const target = e.target as Node;
  if (menuEl.value && !menuEl.value.contains(target)) closeMenu();
}

function onKeyDown(e: KeyboardEvent) {
  if (e.key === "Escape") closeMenu();
}

function logout() {
  store.logout();
  localStorage.removeItem("studybuddy_notice");
  closeMenu();
  router.push("/");
}

const loggedIn = computed(() => {
  const token = store.userToken;
  return store.userID == -1 || store.isTokenExpired(token) ? false : true;
});

onMounted(() => {
  document.addEventListener("click", onDocClick);
  document.addEventListener("keydown", onKeyDown);
});

onBeforeUnmount(() => {
  document.removeEventListener("click", onDocClick);
  document.removeEventListener("keydown", onKeyDown);

  window.removeEventListener("storage", loadUser);
});
</script>

<template>
  <header class="topnav">
    <div class="topnav__inner">
      <RouterLink to="/welcome" class="brand">
        <span class="brand__mark">S</span>
        <span class="brand__name">StudyBuddy</span>
      </RouterLink>

      <nav class="tabs" aria-label="Main navigation">
        <!-- <RouterLink v-if="loggedIn" to="/welcome" class="tab">Home</RouterLink> -->
        <RouterLink v-if="loggedIn" to="/dashboard" class="tab"
          >Dashboard</RouterLink
        >
        <!-- <RouterLink to="/suggestions" class="tab">AI</RouterLink> -->
        <RouterLink v-if="loggedIn" to="/focus" class="tab">Focus</RouterLink>
        <RouterLink v-if="loggedIn" to="/plans" class="tab">Plans</RouterLink>
        <RouterLink v-if="loggedIn" to="/sessions/new" class="tab"
          >Sessions</RouterLink
        >
        <RouterLink v-if="loggedIn" to="/reflection" class="tab"
          >Reflection</RouterLink
        >
      </nav>

      <div v-if="loggedIn" class="menu" ref="menuEl">
        <button
          class="menuBtn"
          type="button"
          :aria-expanded="menuOpen ? 'true' : 'false'"
          aria-haspopup="menu"
          @click="toggleMenu"
        >
          <span class="menuAvatar">{{ initials }}</span>
          <span class="menuLabel">Menu</span>
          <span class="chev" aria-hidden="true">▾</span>
        </button>

        <div v-if="menuOpen" class="menuPanel" role="menu">
          <RouterLink
            class="menuItem"
            role="menuitem"
            to="/profile"
            @click="closeMenu"
          >
            Profile
          </RouterLink>
          <RouterLink
            class="menuItem"
            role="menuitem"
            to="/settings"
            @click="closeMenu"
          >
            Settings
          </RouterLink>
          <RouterLink
            class="menuItem"
            role="menuitem"
            to="/help"
            @click="closeMenu"
          >
            Help
          </RouterLink>
          <RouterLink
            class="menuItem"
            role="menuitem"
            to="/faqs"
            @click="closeMenu"
          >
            FAQs
          </RouterLink>

          <div class="menuDivider"></div>

          <button
            class="menuItem danger"
            role="menuitem"
            type="button"
            @click="logout"
          >
            Log out
          </button>
        </div>
      </div>
    </div>
  </header>
</template>

<style scoped lang="scss">
.topnav {
  background: #ffffff;
  border-bottom: 1px solid rgba(15, 23, 42, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.topnav__inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 14px 18px;
  display: flex;
  align-items: center;
  gap: 18px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}

.brand__mark {
  width: 34px;
  height: 34px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  font-weight: 900;
  color: #ffffff;
  background: #1d4ed8;
}

.brand__name {
  font-weight: 800;
  color: #051741;
  letter-spacing: 0.2px;
}

.tabs {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 22px;
}

.tab {
  color: #475569;
  font-weight: 600;
  text-decoration: none;
  padding: 10px 4px;
  position: relative;
  transition: color 0.15s ease;
}

.tab:hover {
  color: #1d4ed8;
}

.tab.router-link-active {
  color: #1d4ed8;
}

.tab.router-link-active::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: -6px;
  width: 100%;
  height: 2px;
  background: #1d4ed8;
}

.loginBtn {
  margin-left: 14px;
  padding: 10px 14px;
  border-radius: 10px;
  background: #1d4ed8;
  color: #ffffff;
  font-weight: 800;
  text-decoration: none;
  transition: background 0.15s ease;
}

.menu {
  margin-left: 14px;
  position: relative;
}

.menuBtn {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #ffffff;
  cursor: pointer;
  font-weight: 800;
  color: #0f172a;
  transition:
    background 0.15s ease,
    border-color 0.15s ease;
}

.menuBtn:hover {
  background: #f8fafc;
  border-color: rgba(29, 78, 216, 0.25);
}

.menuAvatar {
  width: 28px;
  height: 28px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  font-weight: 900;
  color: #ffffff;
  background: #1d4ed8;
  font-size: 13px;
}

.menuLabel {
  font-weight: 900;
}

.chev {
  opacity: 0.7;
  font-size: 12px;
}

.menuPanel {
  position: absolute;
  right: 0;
  top: calc(100% + 10px);
  width: 210px;
  background: #ffffff;
  border: 1px solid rgba(15, 23, 42, 0.1);
  border-radius: 14px;
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.18);
  overflow: hidden;
  z-index: 120;
}

.menuItem {
  display: block;
  width: 100%;
  text-align: left;
  padding: 12px 14px;
  font-weight: 800;
  color: #0f172a;
  text-decoration: none;
  background: transparent;
  border: none;
  cursor: pointer;
}

.menuItem:hover {
  background: rgba(29, 78, 216, 0.08);
  color: #1d4ed8;
}

.menuDivider {
  height: 1px;
  background: rgba(15, 23, 42, 0.08);
}

.menuItem.danger {
  color: #b91c1c;
}

.menuItem.danger:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #b91c1c;
}

@media (max-width: 900px) {
  .tabs {
    gap: 12px;
  }
  .menuLabel {
    display: none;
  }
}

.loginBtn:hover {
  background: #1e40af;
}
</style>
