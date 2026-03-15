<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();

// UI-only state (later connect to backend)
const displayName = ref("Keyshia Matore");
const email = ref("keyshiamatore@gmail.com");

const darkMode = ref(false);
const compactMode = ref(false);

const emailNotifications = ref(true);
const reminderNotifications = ref(true);

const shareAnalytics = ref(true);

function saveSettings() {
  alert("Saved (UI only for now).");
}

function goToProfile() {
  router.push("/profile");
}

function signOut() {
  router.push("/welcome");
}

function deleteAccount() {
  const ok = confirm("Are you sure? This can't be undone.");
  if (ok) alert("Delete account (UI only for now).");
}
</script>

<template>
  <main class="page settings-page">
    <section class="settings-card">
      <header class="header">
        <div>
          <h1>Settings</h1>
          <p class="sub">Manage your account, preferences, and privacy.</p>
        </div>

        <div class="header-actions">
          <button class="ghost" @click="goToProfile">Back to Profile</button>
          <button class="primary" @click="saveSettings">Save</button>
        </div>
      </header>

      <section class="section">
        <h2>Account</h2>

        <div class="grid">
          <div class="field">
            <label>Display name</label>
            <input v-model="displayName" type="text" />
          </div>

          <div class="field">
            <label>Email</label>
            <input v-model="email" type="email" disabled />
            <p class="hint">Signed in with Google — email is managed by Google.</p>
          </div>
        </div>
      </section>

      <section class="section">
        <h2>Preferences</h2>

        <div class="toggles">
          <label class="toggle">
            <input type="checkbox" v-model="darkMode" />
            <span>
              <strong>Dark mode</strong>
              <small>Use a darker theme across the app.</small>
            </span>
          </label>

          <label class="toggle">
            <input type="checkbox" v-model="compactMode" />
            <span>
              <strong>Compact layout</strong>
              <small>Tighter spacing for smaller screens.</small>
            </span>
          </label>
        </div>
      </section>

      <section class="section">
        <h2>Notifications</h2>

        <div class="toggles">
          <label class="toggle">
            <input type="checkbox" v-model="emailNotifications" />
            <span>
              <strong>Email updates</strong>
              <small>Weekly summaries and important updates.</small>
            </span>
          </label>

          <label class="toggle">
            <input type="checkbox" v-model="reminderNotifications" />
            <span>
              <strong>Study reminders</strong>
              <small>Notifications before your planned sessions.</small>
            </span>
          </label>
        </div>
      </section>

      <section class="section">
        <h2>Privacy</h2>

        <div class="toggles">
          <label class="toggle">
            <input type="checkbox" v-model="shareAnalytics" />
            <span>
              <strong>Share anonymous analytics</strong>
              <small>Help improve StudyBuddy by sharing usage patterns.</small>
            </span>
          </label>
        </div>

        <div class="links">
          <RouterLink to="/privacy">View Privacy Policy</RouterLink>
          <RouterLink to="/terms">View Terms</RouterLink>
        </div>
      </section>

      <section class="section danger">
        <h2>Danger zone</h2>
        <p class="danger-text">
          You can log out anytime. Account deletion is permanent.
        </p>

        <div class="danger-actions">
          <button class="outline" @click="signOut">Log out</button>
          <button class="danger-btn" @click="deleteAccount">Delete account</button>
        </div>
      </section>
    </section>
  </main>
</template>

<style scoped>
.settings-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.settings-card {
  width: min(980px, 94vw);
  margin: 0 auto;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  box-shadow: 0 18px 60px rgba(0, 0, 0, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  padding: 30px;
}

.header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  padding-bottom: 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.14);
  margin-bottom: 22px;
}

.header h1 {
  margin: 0 0 6px;
  font-size: 42px;
  font-weight: 900;
  color: #ffffff;
  letter-spacing: -0.02em;
}

.sub {
  margin: 0;
  color: rgba(255, 255, 255, 0.82);
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.ghost,
.primary,
.outline,
.danger-btn {
  height: 44px;
  padding: 0 16px;
  border-radius: 999px;
  font-weight: 900;
  cursor: pointer;
  transition: background 0.15s ease, transform 0.15s ease, border 0.15s ease;
}

.ghost:hover,
.primary:hover,
.outline:hover,
.danger-btn:hover {
  transform: translateY(-1px);
}

.ghost {
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

.ghost:hover {
  background: rgba(255, 255, 255, 0.2);
}

.primary {
  border: none;
  background: #ffffff;
  color: #0b3a8a;
}

.primary:hover {
  background: rgba(255, 255, 255, 0.92);
}

.section {
  padding: 18px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.section:last-child {
  border-bottom: none;
}

.section h2 {
  margin: 0 0 12px;
  font-size: 20px;
  font-weight: 900;
  color: #ffffff;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.field label {
  display: block;
  font-size: 13px;
  font-weight: 800;
  color: rgba(255, 255, 255, 0.88);
  margin-bottom: 6px;
}

.field input {
  width: 100%;
  height: 44px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: 0 12px;
  font-weight: 700;
  outline: none;
  background: rgba(0, 0, 0, 0.12);
  color: #ffffff;
}

.field input::placeholder {
  color: rgba(255, 255, 255, 0.55);
}

.field input:disabled {
  opacity: 0.75;
  cursor: not-allowed;
}

.field input:focus {
  border-color: rgba(255, 255, 255, 0.4);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.08);
}

.hint {
  margin: 6px 0 0;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  font-weight: 600;
}

.toggles {
  display: grid;
  gap: 10px;
}

.toggle {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.toggle input {
  margin-top: 4px;
  transform: scale(1.1);
}

.toggle strong {
  display: block;
  color: #ffffff;
  font-weight: 900;
}

.toggle small {
  display: block;
  color: rgba(255, 255, 255, 0.76);
  font-weight: 600;
  margin-top: 2px;
  line-height: 1.5;
}

.links {
  margin-top: 12px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.links a {
  color: #ffffff;
  font-weight: 800;
  text-decoration: none;
  border-bottom: 1px solid rgba(255, 255, 255, 0.35);
}

.links a:hover {
  color: rgba(255, 255, 255, 0.9);
}

.danger {
  padding-top: 22px;
}

.danger-text {
  margin: 0 0 12px;
  color: #fecaca;
  font-weight: 700;
}

.danger-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.outline {
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

.outline:hover {
  background: rgba(255, 255, 255, 0.2);
}

.danger-btn {
  border: none;
  background: #ef4444;
  color: white;
}

.danger-btn:hover {
  background: #dc2626;
}

@media (max-width: 780px) {
  .grid {
    grid-template-columns: 1fr;
  }

  .header {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>