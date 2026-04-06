<script setup lang="ts">
import { useStore } from "../store/store";
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();
const store = useStore();

const userId = store.userID;

const loading = ref(true);
const lastSessionId = ref<number | null>(null);

async function loadLastSession() {
  try {
    const res = await fetch(
      `http://localhost:8080/api/study-sessions?userId=${userId}`,
    );
    if (!res.ok) {
      loading.value = false;
      return;
    }

    const sessions = await res.json();
    const activeSession = sessions.find(
      (session: any) => session.status === "ACTIVE",
    );

    if (activeSession) {
      lastSessionId.value = activeSession.sessionId;
    }
  } catch (error) {
    console.error("Failed to load focus landing session:", error);
  } finally {
    loading.value = false;
  }
}

function resumeSession() {
  if (lastSessionId.value) {
    router.push(`/focus/${lastSessionId.value}`);
  }
}

function startNewSession() {
  router.push("/sessions/new");
}

onMounted(loadLastSession);
</script>

<template>
  <main class="page focus-landing-page">
    <div class="focus-landing-header">
      <h1 class="page-title">Focus Mode</h1>
      <p class="page-subtitle">
        Start a new focus session or continue your current one.
      </p>
    </div>

    <section class="focus-landing-card">
      <h2 class="card-title">Choose an option</h2>

      <div v-if="loading" class="info">Loading...</div>

      <div v-else class="actions">
        <button
          v-if="lastSessionId"
          class="btn-primary"
          type="button"
          @click="resumeSession"
        >
          Resume Current Session
        </button>

        <button class="btn-ghost" type="button" @click="startNewSession">
          Start New Session
        </button>
      </div>
    </section>
  </main>
</template>

<style scoped>
.focus-landing-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.focus-landing-header {
  margin-bottom: 20px;
}

.page-title {
  margin: 0 0 8px;
  color: #ffffff;
  font-size: 44px;
  font-weight: 900;
  letter-spacing: -0.02em;
}

.page-subtitle {
  margin: 0;
  color: rgba(255, 255, 255, 0.86);
  font-size: 16px;
}

.focus-landing-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.card-title {
  margin: 0 0 16px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.info {
  color: #ffffff;
  font-weight: 700;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 16px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  background: #ffffff;
  color: #0b3a8a;
  border: none;
  cursor: pointer;
}

.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
  cursor: pointer;
}
</style>
