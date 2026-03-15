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
  reflectionsLogged: 7,
};

const initials = computed(() =>
  user.name
    .split(" ")
    .map((n) => n[0])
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
    <section class="profile-header">
      <div class="avatar">{{ initials }}</div>

      <div class="user-info">
        <h1>{{ user.name }}</h1>
        <p class="email">{{ user.email }}</p>
        <span class="badge">{{ user.provider }} Account</span>
      </div>
    </section>

    <section class="stats">
      <div class="stat">
        <div class="value">{{ user.sessionsCompleted }}</div>
        <div class="label">Sessions Completed</div>
      </div>

      <div class="stat">
        <div class="value">{{ user.reflectionsLogged }}</div>
        <div class="label">Reflections Logged</div>
      </div>
    </section>

    <section class="actions">
      <button class="secondary-btn" @click="goToSettings">
        Settings
      </button>

      <button class="danger-btn" @click="logout">
        Log Out
      </button>
    </section>
  </main>
</template>

<style scoped>
.profile-page {
  max-width: 850px;
  margin: 0 auto;
  padding: 60px 20px;
  color: white;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 40px;
}

.avatar {
  width: 90px;
  height: 90px;
  border-radius: 999px;
  background: linear-gradient(180deg, #ffffff, #e2e8f0);
  color: #0b3a8a;
  font-size: 28px;
  font-weight: 900;
  display: grid;
  place-items: center;
}

.user-info h1 {
  margin: 0 0 6px;
  font-size: 48px;
  font-weight: 900;
  color: #ffffff;
  letter-spacing: -0.02em;
}

.email {
  margin: 0 0 8px;
  color: rgba(255, 255, 255, 0.88);
  font-size: 18px;
}

.badge {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

.stat {
  padding: 20px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.25);
}

.value {
  font-size: 36px;
  font-weight: 900;
  color: #ffffff;
}

.label {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.82);
  font-size: 15px;
}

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
  border: 2px solid white;
  background: transparent;
  color: white;
  font-weight: 900;
  cursor: pointer;
  transition: 0.2s ease;
}

.secondary-btn:hover {
  background: rgba(255, 255, 255, 0.15);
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
  transition: 0.2s ease;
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

  .user-info h1 {
    font-size: 42px;
  }
}
</style>