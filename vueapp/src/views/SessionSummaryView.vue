<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";

// This file handles the session summary page that users see after
// completing a focus session, showing a recap of their activities,
// session results, and a next step into reflection.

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

type SessionActivity = {
  sessionActivityId: number;
  sessionId: number;
  activityName: string;
  durationMinutes: number;
  activityOrder: number;
  note: string | null;
  isCompleted: boolean;
};

const route = useRoute();

const userId = 1;
const sessionId = Number(route.params.id);

const loading = ref(true);
const error = ref<string | null>(null);

const session = ref<StudySession | null>(null);
const activities = ref<SessionActivity[]>([]);

/**
 * Total planned session time based on all activities.
 */
const totalTime = computed(() =>
  activities.value.reduce((sum, activity) => sum + activity.durationMinutes, 0),
);

/**
 * Number of completed activities.
 */
const completedActivities = computed(
  () => activities.value.filter((activity) => activity.isCompleted).length,
);

/**
 * Total completed time.
 */
const completedTime = computed(() =>
  activities.value
    .filter((activity) => activity.isCompleted)
    .reduce((sum, activity) => sum + activity.durationMinutes, 0),
);

/**
 * Number of break activities detected by name.
 */
const breaksTaken = computed(
  () =>
    activities.value.filter((activity) =>
      activity.activityName.toLowerCase().includes("break"),
    ).length,
);

/**
 * Percentage of activities completed.
 */
const completionRate = computed(() => {
  if (activities.value.length === 0) return 0;
  return Math.round(
    (completedActivities.value / activities.value.length) * 100,
  );
});

/**
 * Short feedback line based on completion percentage.
 */
const summaryMessage = computed(() => {
  if (completionRate.value === 100) {
    return "You completed everything in your session.";
  }

  if (completionRate.value >= 70) {
    return "Strong progress made in this session.";
  }

  if (completionRate.value >= 40) {
    return "Good progress. You can build on this next time.";
  }

  return "You made a start. Smaller activity blocks may help next time.";
});

async function loadSummary() {
  try {
    loading.value = true;
    error.value = null;

    const sessionRes = await fetch(
      `http://localhost:8080/api/study-sessions/${sessionId}?userId=${userId}`,
    );

    if (!sessionRes.ok) {
      throw new Error("Failed to load session summary.");
    }

    session.value = await sessionRes.json();

    const activitiesRes = await fetch(
      `http://localhost:8080/api/session-activities?sessionId=${sessionId}`,
    );

    if (!activitiesRes.ok) {
      throw new Error("Failed to load session activities.");
    }

    const activityData = await activitiesRes.json();

    activities.value = activityData
      .map((item: SessionActivity) => ({
        ...item,
        note: item.note ?? null,
      }))
      .sort((a: SessionActivity, b: SessionActivity) => a.activityOrder - b.activityOrder);
  } catch (e: unknown) {
    error.value =
      e instanceof Error ? e.message : "Failed to load session summary.";
  } finally {
    loading.value = false;
  }
}

onMounted(loadSummary);
</script>

<template>
  <main class="page summary-page">
    <div class="summary-header">
      <h1 class="page-title">Session Summary</h1>
      <p class="page-subtitle">
        Review your session and carry this momentum forward.
      </p>
    </div>

    <div v-if="loading" class="info">Loading summary...</div>

    <div v-else-if="error" class="error" role="alert">
      {{ error }}
    </div>

    <section
      v-else
      class="summary-card"
      role="region"
      aria-label="Session summary results"
    >
      <div class="summary-highlight">
        <div class="summary-percent">{{ completionRate }}%</div>
        <div class="summary-text">{{ summaryMessage }}</div>
      </div>

      <div class="progress" aria-hidden="true">
        <div class="progress-bar" :style="{ width: completionRate + '%' }"></div>
      </div>

      <h2 class="card-title">Results</h2>

      <div class="stats">
        <div class="stat">
          <div class="stat-label">Planned time</div>
          <div class="stat-value">{{ totalTime }} min</div>
        </div>

        <div class="stat">
          <div class="stat-label">Tasks completed</div>
          <div class="stat-value">{{ completedActivities }}</div>
        </div>

        <div class="stat">
          <div class="stat-label">Breaks taken</div>
          <div class="stat-value">{{ breaksTaken }}</div>
        </div>
      </div>

      <div class="stats secondary-stats">
        <div class="stat">
          <div class="stat-label">Focus time completed</div>
          <div class="stat-value">{{ completedTime }} min</div>
        </div>

        <div class="stat">
          <div class="stat-label">Session title</div>
          <div class="stat-value small">{{ session?.title || "Session" }}</div>
        </div>

        <div class="stat">
          <div class="stat-label">Status</div>
          <div class="stat-value small">
            {{ session?.status || "COMPLETED" }}
          </div>
        </div>
      </div>

      <div v-if="activities.length" class="activity-summary">
        <h3 class="activity-summary-title">Activity Recap</h3>

        <ul class="activity-list">
          <li
            v-for="activity in activities"
            :key="activity.sessionActivityId"
            class="activity-item"
          >
            <div>
              <div class="activity-name">{{ activity.activityName }}</div>
              <div class="activity-meta">{{ activity.durationMinutes }} min</div>
              <div v-if="activity.note" class="activity-note">
                {{ activity.note }}
              </div>
            </div>

            <div
              class="activity-status"
              :class="{ done: activity.isCompleted, pending: !activity.isCompleted }"
              :aria-label="activity.isCompleted ? 'Completed activity' : 'Incomplete activity'"
            >
              {{ activity.isCompleted ? "Completed" : "Not completed" }}
            </div>
          </li>
        </ul>
      </div>

      <div class="actions">
        <RouterLink
        class="btn-primary"
        :to="`/reflection?sessionId=${sessionId}`"
        > 
  Reflect on Session
</RouterLink>
        <RouterLink class="btn-ghost" to="/dashboard">
          Back to Dashboard
        </RouterLink>

        <RouterLink class="btn-ghost" to="/sessions/new">
          Start Another Session
        </RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.summary-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.summary-header {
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
  line-height: 1.5;
}

.summary-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.summary-highlight {
  text-align: center;
  margin-bottom: 16px;
}

.summary-percent {
  font-size: 56px;
  font-weight: 900;
  color: #ffffff;
  line-height: 1;
}

.summary-text {
  margin-top: 8px;
  font-size: 15px;
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.5;
}

.progress {
  height: 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.2);
  margin: 12px 0 24px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: 999px;
  background: #ffffff;
}

.card-title {
  margin: 0 0 16px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.info {
  margin-top: 12px;
  color: #ffffff;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
}

.stats {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

.secondary-stats {
  margin-top: 14px;
}

@media (min-width: 900px) {
  .stats {
    grid-template-columns: repeat(3, 1fr);
  }
}

.stat {
  padding: 16px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  text-align: center;
}

.stat-label {
  font-weight: 700;
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
}

.stat-value {
  font-size: 28px;
  font-weight: 900;
  color: #ffffff;
  margin-top: 6px;
}

.stat-value.small {
  font-size: 20px;
  word-break: break-word;
}

.activity-summary {
  margin-top: 24px;
}

.activity-summary-title {
  margin: 0 0 14px;
  font-size: 20px;
  font-weight: 900;
  color: #ffffff;
}

.activity-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 10px;
}

.activity-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.activity-name {
  font-weight: 900;
  color: #ffffff;
}

.activity-meta {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.activity-note {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  line-height: 1.4;
}

.activity-status {
  font-weight: 800;
  align-self: center;
  white-space: nowrap;
}

.activity-status.done {
  color: #bbf7d0;
}

.activity-status.pending {
  color: #fde68a;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 24px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  text-decoration: none;
  background: #ffffff;
  color: #0b3a8a;
  transition: background 0.15s ease, transform 0.15s ease;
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
  text-decoration: none;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: background 0.15s ease, transform 0.15s ease;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}
</style>