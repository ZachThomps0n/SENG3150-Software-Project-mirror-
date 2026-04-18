<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";

// This file handles the profile page where users can view their account information, see some basic stats about their study sessions and reflections, and log out.

const router = useRouter();

type StoredUser = {
  userId?: number;
  firstName?: string;
  lastName?: string;
  email?: string;
  message?: string;
};

type StudySession = {
  sessionId: number;
  planId?: number | null;
  userId: number;
  title: string;
  status: string;
  startedAt?: string | null;
  completedAt?: string | null;
  totalMinutes: number;
};

const rawUser = localStorage.getItem("studybuddy_user");
const storedUser: StoredUser = rawUser ? JSON.parse(rawUser) : {};

const reflectionsLogged = ref(0);
const sessionsCompleted = ref(0);

const fullName = computed(() => {
  const first = storedUser.firstName ?? "";
  const last = storedUser.lastName ?? "";
  const name = `${first} ${last}`.trim();
  return name || "StudyBuddy User";
});

const email = computed(() => storedUser.email || "No email available");
const provider = computed(() => "Google");
const userId = computed(() => storedUser.userId ?? null);

const initials = computed(() =>
  fullName.value
    .split(" ")
    .filter(Boolean)
    .map((n) => n[0])
    .join("")
    .toUpperCase(),
);

async function loadReflectionCount() {
  if (!storedUser.userId) return;

  try {
    const res = await fetch(
      `http://localhost:8080/api/reflections/user/${storedUser.userId}`,
    );

    if (!res.ok) {
      throw new Error("Failed to load reflections.");
    }

    const data = await res.json();
    reflectionsLogged.value = Array.isArray(data) ? data.length : 0;
  } catch (err) {
    console.error("Could not load reflection count:", err);
    reflectionsLogged.value = 0;
  }
}

async function loadSessionCount() {
  if (!storedUser.userId) return;

  try {
    const res = await fetch(
      `http://localhost:8080/api/study-sessions?userId=${storedUser.userId}`,
    );

    if (!res.ok) {
      throw new Error("Failed to load sessions.");
    }

    const data: StudySession[] = await res.json();

    sessionsCompleted.value = Array.isArray(data)
      ? data.filter((session) => session.status === "COMPLETED").length
      : 0;
  } catch (err) {
    console.error("Could not load session count:", err);
    sessionsCompleted.value = 0;
  }
}

function goToSettings() {
  router.push("/settings");
}

function logout() {
  localStorage.removeItem("studybuddy_user");
  localStorage.removeItem("studybuddy_notice");
  localStorage.removeItem("dashboard_notice");
  router.push("/");
}

onMounted(() => {
  loadReflectionCount();
  loadSessionCount();
});
</script>

<template>
  <main class="page profile-page">
    <section class="profile-card">
      <div class="profile-header">
        <div class="avatar">{{ initials }}</div>

        <div class="user-info">
          <h1>{{ fullName }}</h1>
          <p class="email">{{ email }}</p>
          <span class="badge">{{ provider }} Account</span>
          <p v-if="userId" class="meta">User ID: {{ userId }}</p>
        </div>
      </div>

      <div class="stats">
        <div class="stat">
          <div class="value">{{ sessionsCompleted }}</div>
          <div class="label">Sessions Completed</div>
        </div>

        <div class="stat">
          <div class="value">{{ reflectionsLogged }}</div>
          <div class="label">Reflections Logged</div>
        </div>
      </div>

      <div class="actions">
        <button class="secondary-btn" @click="goToSettings">
          Account Settings
        </button>
        <button class="danger-btn" @click="logout">
          Log Out
        </button>
      </div>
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

.meta {
  margin-top: 10px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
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