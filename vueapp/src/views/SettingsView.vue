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
  // Later: call backend / store
  alert("Saved (UI only for now).");
}

function goToProfile() {
  router.push("/profile");
}

function signOut() {
  // Later: clear auth + backend logout
  router.push("/welcome");
}

function deleteAccount() {
  // Later: confirm + backend delete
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

      <!-- Account -->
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

      <!-- Preferences -->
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

      <!-- Notifications -->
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

      <!-- Privacy -->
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

      <!-- Danger -->
      <section class="section danger">
        <h2>Danger zone</h2>
        <p class="danger-text">
          You can sign out anytime. Account deletion is permanent.
        </p>

        <div class="danger-actions">
          <button class="outline" @click="signOut">Sign out</button>
          <button class="danger-btn" @click="deleteAccount">Delete account</button>
        </div>
      </section>
    </section>
  </main>
</template>

<style scoped>
.settings-page {
  display: grid;
  place-items: center;
  padding: 40px 18px;
}

.settings-card {
  width: min(980px, 94vw);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 28px 80px rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(15, 23, 42, 0.08);
  padding: 30px;
}

.header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  padding-bottom: 18px;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
  margin-bottom: 22px;
}

.header h1 {
  margin: 0 0 6px;
  font-size: 28px;
  font-weight: 900;
  color: #0f172a;
}

.sub {
  margin: 0;
  color: #64748b;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.ghost {
  height: 44px;
  padding: 0 14px;
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.14);
  background: white;
  font-weight: 900;
  cursor: pointer;
}
.ghost:hover {
  background: #f1f5f9;
}

.primary {
  height: 44px;
  padding: 0 16px;
  border-radius: 999px;
  border: none;
  background: #1d4ed8;
  color: white;
  font-weight: 900;
  cursor: pointer;
}
.primary:hover {
  background: #1e40af;
}

.section {
  padding: 18px 0;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
}

.section:last-child {
  border-bottom: none;
}

.section h2 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 900;
  color: #0f172a;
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
  color: #334155;
  margin-bottom: 6px;
}

.field input {
  width: 100%;
  height: 44px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.14);
  padding: 0 12px;
  font-weight: 700;
  outline: none;
}
.field input:focus {
  border-color: rgba(29, 78, 216, 0.5);
  box-shadow: 0 0 0 4px rgba(29, 78, 216, 0.12);
}

.hint {
  margin: 6px 0 0;
  font-size: 12px;
  color: #64748b;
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
  padding: 12px;
  border-radius: 14px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.06);
}

.toggle input {
  margin-top: 4px;
  transform: scale(1.1);
}

.toggle strong {
  display: block;
  color: #0f172a;
  font-weight: 900;
}

.toggle small {
  display: block;
  color: #64748b;
  font-weight: 600;
  margin-top: 2px;
}

.links {
  margin-top: 12px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.links a {
  color: #1d4ed8;
  font-weight: 900;
  text-decoration: none;
}
.links a:hover {
  text-decoration: underline;
}

.danger {
  padding-top: 22px;
}

.danger-text {
  margin: 0 0 12px;
  color: #b91c1c;
  font-weight: 700;
}

.danger-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.outline {
  height: 44px;
  padding: 0 16px;
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.14);
  background: white;
  font-weight: 900;
  cursor: pointer;
}
.outline:hover {
  background: #f1f5f9;
}

.danger-btn {
  height: 44px;
  padding: 0 16px;
  border-radius: 999px;
  border: none;
  background: #ef4444;
  color: white;
  font-weight: 900;
  cursor: pointer;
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