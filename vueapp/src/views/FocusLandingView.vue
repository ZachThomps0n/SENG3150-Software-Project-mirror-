<script setup lang="ts">
import { useStore } from "../store/store";
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";

/**
 * Focus landing page
 * Lets users resume an active session, start a new one,
 * and view recent sessions and focus information.
 */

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

type FocusStats = {
  totalSessions: number;
  totalFocusMinutes: number;
  averageFocusBlock: number;
};

const router = useRouter();
const store = useStore();

const userId = store.userID || 1;

const loading = ref(true);
const error = ref<string | null>(null);

const lastSessionId = ref<number | null>(null);
const lastSessionTitle = ref("");
const lastSessionMinutes = ref(0);

const recentSessions = ref<StudySession[]>([]);
const stats = ref<FocusStats>({
  totalSessions: 0,
  totalFocusMinutes: 0,
  averageFocusBlock: 0,
});

const statsLoaded = ref(false);

const showStats = ref(false);
const showRecentSessions = ref(true);
const showTip = ref(false);

const hasResumeSession = computed(() => lastSessionId.value !== null);

/**
 * Loads active and recent session data for the landing page.
 * Stats can also be loaded here when the backend endpoint is ready.
 */
async function loadFocusLandingData() {
  try {
    loading.value = true;
    error.value = null;

    const res = await fetch(
      `http://localhost:8080/api/study-sessions?userId=${userId}`,
    );

    if (!res.ok) {
      throw new Error("Failed to load focus data.");
    }

    const sessions: StudySession[] = await res.json();

    recentSessions.value = sessions.slice(0, 4);

    const activeSession = sessions.find(
      (session: StudySession) => session.status === "ACTIVE",
    );

    if (activeSession) {
      lastSessionId.value = activeSession.sessionId;
      lastSessionTitle.value = activeSession.title;
      lastSessionMinutes.value = activeSession.totalMinutes;
    } else {
      lastSessionId.value = null;
      lastSessionTitle.value = "";
      lastSessionMinutes.value = 0;
    }

    // Enable this when the stats endpoint is ready and working.
    /*
    const statsRes = await fetch(`http://localhost:8080/api/focus/stats/${userId}`);
    if (statsRes.ok) {
      stats.value = await statsRes.json();
      statsLoaded.value = true;
    }
    */
  } catch (err) {
    console.error("Failed to load focus landing data:", err);
    error.value = "Unable to load focus mode right now.";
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

function getSessionActionLabel(session: StudySession) {
  if (session.status === "ACTIVE") return "Resume";
  if (session.status === "COMPLETED") return "Summary";
  return "Edit";
}

function openSession(session: StudySession) {
  if (session.status === "ACTIVE") {
    router.push(`/focus/${session.sessionId}`);
    return;
  }

  if (session.status === "COMPLETED") {
    router.push(`/sessions/${session.sessionId}/summary`);
    return;
  }

  router.push(`/sessions/${session.sessionId}/edit`);
}

function toggleStats() {
  showStats.value = !showStats.value;
}

function toggleRecentSessions() {
  showRecentSessions.value = !showRecentSessions.value;
}

function toggleTip() {
  showTip.value = !showTip.value;
}

onMounted(() => {
  loadFocusLandingData();
});
</script>

<template>
  <main class="page focus-landing-page">
    <div class="focus-landing-header">
      <h1 class="page-title">Focus Details</h1>
      <p class="page-subtitle">
        Resume a session or start a new one when you're ready.
      </p>
    </div>

    <div v-if="loading" class="info">Loading focus mode...</div>

    <div v-else-if="error" class="error">
      {{ error }}
    </div>

    <div v-else class="focus-layout">
      <!-- Main entry card -->
      <section class="focus-hero-card">
        <div class="hero-badge">Focus Hub</div>
        <h2 class="hero-title">Ready to begin?</h2>
        <p class="hero-text">
          Jump back into your current session or create a new one with your
          planned activities.
        </p>

        <div class="actions">
          <button
            v-if="hasResumeSession"
            class="btn-primary"
            type="button"
            @click="resumeSession"
          >
            Resume Session
          </button>

          <button class="btn-ghost" type="button" @click="startNewSession">
            New Session
          </button>
        </div>

        <div v-if="hasResumeSession" class="resume-box">
          <div class="resume-label">Active session</div>
          <div class="resume-title">{{ lastSessionTitle }}</div>
          <div class="resume-meta">{{ lastSessionMinutes }} min planned</div>
        </div>

        <div v-else class="resume-box">
          <div class="resume-label">No active session</div>
          <div class="resume-title">Create a new study session</div>
          <div class="resume-meta">
            Add activities first, then start Focus Mode.
          </div>
        </div>
      </section>

      <!-- Stats -->
      <section v-if="statsLoaded" class="focus-card compact-card">
        <button class="section-toggle" type="button" @click="toggleStats">
          <span>Focus Stats</span>
          <span>{{ showStats ? "−" : "+" }}</span>
        </button>

        <div v-if="showStats" class="section-body">
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-value">{{ stats.totalSessions }}</div>
              <div class="stat-label">Sessions completed</div>
            </div>

            <div class="stat-item">
              <div class="stat-value">
                {{ Math.round(stats.totalFocusMinutes) }}
              </div>
              <div class="stat-label">Total focus minutes</div>
            </div>

            <div class="stat-item">
              <div class="stat-value">
                {{ Math.round(stats.averageFocusBlock) }}
              </div>
              <div class="stat-label">Average session length</div>
            </div>
          </div>
        </div>
      </section>

      <!-- Recent sessions -->
      <section class="focus-card compact-card">
        <button class="section-toggle" type="button" @click="toggleRecentSessions">
          <span>Recent Sessions</span>
          <span>{{ showRecentSessions ? "−" : "+" }}</span>
        </button>

        <div v-if="showRecentSessions" class="section-body">
          <div v-if="recentSessions.length === 0" class="empty-state">
            No sessions yet. Start your first one to build momentum.
          </div>

          <div v-else class="recent-list">
            <article
              v-for="session in recentSessions"
              :key="session.sessionId"
              class="recent-item"
            >
              <div class="recent-main">
                <div class="recent-name">{{ session.title }}</div>
                <div class="recent-meta">
                  {{ session.totalMinutes }} min · {{ session.status }}
                </div>
              </div>

              <button
                class="small-btn"
                type="button"
                @click="openSession(session)"
              >
                {{ getSessionActionLabel(session) }}
              </button>
            </article>
          </div>
        </div>
      </section>

      <!-- Quick tip -->
      <section class="focus-card compact-card">
        <button class="section-toggle" type="button" @click="toggleTip">
          <span>Quick Tip</span>
          <span>{{ showTip ? "−" : "+" }}</span>
        </button>

        <div v-if="showTip" class="section-body">
          <p class="tip-text">
            Start small and stay consistent. One good session still counts as
            progress.
          </p>
        </div>
      </section>
    </div>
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
  max-width: 42rem;
}

.info {
  color: #ffffff;
  font-weight: 700;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
}

.focus-layout {
  display: grid;
  gap: 18px;
}

.focus-hero-card,
.focus-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.focus-hero-card {
  padding: 28px;
}

.compact-card {
  padding: 18px 20px;
}

.hero-badge {
  display: inline-block;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 12px;
  font-weight: 800;
  color: #ffffff;
  margin-bottom: 12px;
}

.hero-title {
  margin: 0 0 10px;
  font-size: 30px;
  font-weight: 900;
  color: #ffffff;
}

.hero-text {
  margin: 0;
  max-width: 60ch;
  color: rgba(255, 255, 255, 0.86);
  line-height: 1.6;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 20px;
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
  transition:
    background 0.15s ease,
    transform 0.15s ease;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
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
  transition:
    background 0.15s ease,
    transform 0.15s ease;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

.resume-box {
  margin-top: 20px;
  padding: 16px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.resume-label {
  font-size: 12px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.78);
}

.resume-title {
  margin-top: 6px;
  font-size: 20px;
  font-weight: 900;
  color: #ffffff;
}

.resume-meta {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
}

.section-toggle {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: transparent;
  color: #ffffff;
  border: none;
  font-size: 22px;
  font-weight: 900;
  cursor: pointer;
  padding: 0;
}

.section-body {
  margin-top: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

@media (min-width: 900px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

.stat-item {
  padding: 16px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.stat-value {
  font-size: 30px;
  font-weight: 900;
  color: #ffffff;
}

.stat-label {
  margin-top: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.recent-list {
  display: grid;
  gap: 12px;
}

.recent-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.recent-main {
  min-width: 0;
}

.recent-name {
  font-weight: 900;
  color: #ffffff;
}

.recent-meta {
  margin-top: 4px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.small-btn {
  padding: 10px 14px;
  border-radius: 999px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
  cursor: pointer;
}

.small-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.empty-state {
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.5;
}

.tip-text {
  margin: 0;
  color: rgba(255, 255, 255, 0.84);
  line-height: 1.6;
}
</style>