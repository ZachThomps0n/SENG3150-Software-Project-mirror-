<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();

// For now this is placeholder data.
  
const user = {
  name: "Keyshia Matore",
  email: "keyshiamatore@gmail.com",
  provider: "Google",
  sessionsCompleted: 12,
  reflectionsLogged: 7
};

const initials = computed(() =>
  user.name
    .split(" ")
    .map(n => n[0])
    .join("")
);

function goToSettings() {
  router.push("/settings");
}

function logout() {
  // Later: clear session + backend logout
  router.push("/welcome");
}
</script>

<template>
  <main class="page profile-page">
    <section class="profile-card">
      
      <!-- Header -->
      <div class="profile-header">
        <div class="avatar">{{ initials }}</div>
        <div class="user-info">
          <h1>{{ user.name }}</h1>
          <p class="email">{{ user.email }}</p>
          <span class="badge">{{ user.provider }} Account</span>
        </div>
      </div>

      <!-- Stats -->
      <div class="stats">
        <div class="stat">
          <div class="value">{{ user.sessionsCompleted }}</div>
          <div class="label">Sessions Completed</div>
        </div>
        <div class="stat">
          <div class="value">{{ user.reflectionsLogged }}</div>
          <div class="label">Reflections Logged</div>
        </div>
      </div>

      <!-- Actions -->
      <div class="actions">
        <button class="secondary-btn" @click="goToSettings">
          Account Settings
        </button>
        <button class="danger-btn" @click="logout">
          Sign Out
        </button>
      </div>

    </section>
  </main>
</template>

<style scoped>
.profile-page {
  display: grid;
  place-items: center;
  padding: 40px 18px;
}

.profile-card {
  width: min(900px, 94vw);
  padding: 34px;
  border-radius: 22px;
  background: rgba(255,255,255,0.96);
  box-shadow: 0 28px 80px rgba(0,0,0,0.20);
  border: 1px solid rgba(15,23,42,0.08);
}

/* HEADER */
.profile-header {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-bottom: 30px;
}

.avatar {
  width: 90px;
  height: 90px;
  border-radius: 999px;
  background: linear-gradient(180deg, #1d4ed8, #1e40af);
  color: white;
  font-size: 28px;
  font-weight: 900;
  display: grid;
  place-items: center;
  box-shadow: 0 10px 25px rgba(0,0,0,0.18);
}

.user-info h1 {
  margin: 0 0 6px;
  font-size: 28px;
  font-weight: 900;
  color: #0f172a;
}

.email {
  margin: 0 0 8px;
  color: #475569;
  font-weight: 600;
}

.badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  background: rgba(29, 78, 216, 0.10);
  color: #1d4ed8;
}

/* STATS */
.stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18px;
  margin-bottom: 28px;
}

.stat {
  background: #f8fafc;
  padding: 20px;
  border-radius: 16px;
  text-align: center;
  border: 1px solid rgba(15,23,42,0.08);
}

.value {
  font-size: 28px;
  font-weight: 900;
  color: #0f172a;
}

.label {
  margin-top: 6px;
  font-size: 13px;
  font-weight: 700;
  color: #64748b;
}

/* ACTIONS */
.actions {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}

.secondary-btn {
  flex: 1;
  min-width: 180px;
  height: 48px;
  border-radius: 999px;
  border: 1px solid rgba(15,23,42,0.14);
  background: white;
  font-weight: 900;
  cursor: pointer;
}

.secondary-btn:hover {
  background: #f1f5f9;
}

.danger-btn {
  flex: 1;
  min-width: 180px;
  height: 48px;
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

@media (max-width: 700px) {
  .profile-header {
    flex-direction: column;
    text-align: center;
  }
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>