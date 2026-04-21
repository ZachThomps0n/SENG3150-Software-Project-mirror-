<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "../store/store";
import axios from "axios";

/**
 * Focus Mode page
 * Runs a study session one activity at a time.
 * Users can start, pause, reset, skip, and complete activities.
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
const router = useRouter();
const store = useStore();

const userID = computed(() => {
  return store.userID;
});
const sessionId = Number(route.params.id);

const loading = ref(true);
const error = ref<string | null>(null);
const running = ref(false);
const finishing = ref(false);

const session = ref<StudySession | null>(null);
const activities = ref<SessionActivity[]>([]);
const currentIndex = ref(0);
const secondsLeft = ref(0);

let timer: number | null = null;

/**
 * Activities are always shown in activity order.
 */
const sortedActivities = computed(() =>
  [...activities.value].sort((a, b) => a.activityOrder - b.activityOrder),
);

/**
 * Current active activity block.
 */
const currentActivity = computed(
  () => sortedActivities.value[currentIndex.value] ?? null,
);

/**
 * Completed activity list.
 */
const completedActivities = computed(() =>
  sortedActivities.value.filter((activity) => activity.isCompleted),
);

const completedCount = computed(() => completedActivities.value.length);
const totalActivities = computed(() => sortedActivities.value.length);

/**
 * Total planned time for the whole session.
 */
const totalMinutes = computed(() =>
  sortedActivities.value.reduce(
    (sum, activity) => sum + activity.durationMinutes,
    0,
  ),
);

/**
 * Total time completed so far.
 */
const completedMinutes = computed(() =>
  completedActivities.value.reduce(
    (sum, activity) => sum + activity.durationMinutes,
    0,
  ),
);

/**
 * Progress for the current activity only.
 */
const progressPct = computed(() => {
  if (!currentActivity.value) return 0;

  const total = currentActivity.value.durationMinutes * 60;
  if (total <= 0) return 0;

  return Math.min(
    100,
    Math.max(0, Math.round(((total - secondsLeft.value) / total) * 100)),
  );
});

/**
 * Formats seconds into MM:SS display.
 */
const mmss = computed(() => {
  const mins = Math.floor(secondsLeft.value / 60);
  const secs = secondsLeft.value % 60;
  return `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
});

// async function loadFocusStats() {
//   try {
//     const res = await axios.get(
//       `http://localhost:8080/api/focus/stats/${userID.value}`,
//     );

//     stats.value = await res.data;
//   } catch (err) {
//     console.error("Failed to load focus stats:", err);
//   }
// }

async function loadFocusSession() {
  try {
    loading.value = true;
    error.value = null;

    const sessionRes = await axios.get(
      `http://localhost:8080/api/study-sessions/${sessionId}?userId=${userID.value}`,
    );

    session.value = await sessionRes.data;

    const activitiesRes = await axios.get(
      `http://localhost:8080/api/session-activities?sessionId=${sessionId}`,
    );

    const activityData = await activitiesRes.data;
    activities.value = activityData
      .map((item: SessionActivity) => ({
        ...item,
        note: item.note ?? null,
      }))
      .sort(
        (a: SessionActivity, b: SessionActivity) =>
          a.activityOrder - b.activityOrder,
      );

    if (activities.value.length > 0) {
      const firstIncompleteIndex = activities.value.findIndex(
        (activity) => !activity.isCompleted,
      );
      currentIndex.value = firstIncompleteIndex >= 0 ? firstIncompleteIndex : 0;
      syncTimerToCurrentActivity();
    }
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to load focus mode.";
  } finally {
    loading.value = false;
  }
}

/**
 * Sets the timer length to the current activity duration.
 */
function syncTimerToCurrentActivity() {
  if (!currentActivity.value) {
    secondsLeft.value = 0;
    return;
  }

  secondsLeft.value = currentActivity.value.durationMinutes * 60;
}

/**
 * Starts the countdown timer.
 */
function startTimer() {
  if (running.value || !currentActivity.value || finishing.value) return;

  running.value = true;

  timer = window.setInterval(async () => {
    if (secondsLeft.value > 0) {
      secondsLeft.value -= 1;
      return;
    }

    await completeCurrentActivityAndContinue();
  }, 1000);
}

/**
 * Stops the countdown timer.
 */
function stopTimer() {
  running.value = false;

  if (timer !== null) {
    window.clearInterval(timer);
    timer = null;
  }
}

/**
 * Resets the current activity timer.
 */
function resetTimer() {
  stopTimer();
  syncTimerToCurrentActivity();
}

/**
 * Marks the current activity as completed in the backend.
 */
async function markCurrentActivityComplete() {
  if (!currentActivity.value) return;

  const activityId = currentActivity.value.sessionActivityId;

  try {
    const res = await axios.post(
      `http://localhost:8080/api/session-activities/${activityId}/complete`,
    );
  } catch (err) {
    error.value = "Failed to mark activity complete.";
  }

  currentActivity.value.isCompleted = true;
}

/**
 * Completes the current activity and moves to the next one.
 */
async function completeCurrentActivityAndContinue() {
  try {
    await markCurrentActivityComplete();
    stopTimer();

    if (currentIndex.value < sortedActivities.value.length - 1) {
      currentIndex.value += 1;
      syncTimerToCurrentActivity();
    } else {
      await finishSession();
    }
  } catch (e: unknown) {
    stopTimer();
    error.value =
      e instanceof Error
        ? e.message
        : "Failed to complete the current activity.";
  }
}

/**
 * Skips to the next activity.
 */
async function skipActivity() {
  stopTimer();

  if (currentIndex.value < sortedActivities.value.length - 1) {
    currentIndex.value += 1;
    syncTimerToCurrentActivity();
  } else {
    await finishSession();
  }
}

/**
 * Marks the whole session as completed and goes to the summary page.
 */
async function finishSession() {
  try {
    finishing.value = true;
    stopTimer();

    try {
      const res = await axios.post(
        `http://localhost:8080/api/study-sessions/${sessionId}/complete?userId=${userID.value}`,
      );
    } catch (err) {
      error.value = "Failed to complete session";
    }

    router.push(`/sessions/${sessionId}/summary`);
  } catch (e: unknown) {
    error.value =
      e instanceof Error ? e.message : "Failed to complete session.";
  } finally {
    finishing.value = false;
  }
}

onMounted(loadFocusSession);
onBeforeUnmount(stopTimer);
</script>

<template>
  <main class="page focus-page">
    <header class="focus-header">
      <h1 class="page-title">Focus Mode</h1>
      <p class="page-subtitle">
        Work through your session activities one by one.
      </p>
    </header>

    <div v-if="loading" class="info">Loading focus session...</div>

    <div v-else-if="error" class="error">
      {{ error }}
    </div>

    <div v-else class="focus-layout">
      <section class="focus-card timer-card">
        <div class="timer-top">
          <div>
            <div class="pill">Current Activity</div>
            <div class="subtle">
              {{ currentIndex + 1 }} of {{ totalActivities }}
            </div>
          </div>

          <div class="cycle-box">
            <div class="subtle">Completed</div>
            <div class="cycle-num">
              {{ completedCount }}/{{ totalActivities }}
            </div>
          </div>
        </div>

        <div v-if="currentActivity" class="activity-heading">
          <h2 class="activity-title">{{ currentActivity.activityName }}</h2>
          <p v-if="currentActivity.note" class="activity-note">
            {{ currentActivity.note }}
          </p>
        </div>

        <div class="time">{{ mmss }}</div>

        <div class="progress">
          <div class="progress-bar" :style="{ width: progressPct + '%' }"></div>
        </div>

        <div class="progress-meta">
          <span>{{ progressPct }}%</span>
          <span class="subtle">{{ running ? "Running..." : "Paused" }}</span>
        </div>

        <div class="actions">
          <button class="btn-ghost" type="button" @click="resetTimer">
            Reset
          </button>
          <button
            class="btn-primary"
            type="button"
            @click="running ? stopTimer() : startTimer()"
            :disabled="finishing"
          >
            {{ running ? "Pause" : "Start" }}
          </button>
          <button
            class="btn-ghost"
            type="button"
            @click="skipActivity"
            :disabled="finishing"
          >
            Next Activity
          </button>
        </div>

        <div class="tip-box">
          <strong>Current block:</strong>
          Complete this activity, then move to the next one in your session
          plan.
        </div>

        <!-- <h3 class="upnext-title stats-title">Focus Stats</h3>
        <div class="upnext">
          <div class="upnext-item">
            <div class="upnext-label">Sessions completed</div>
            <div class="upnext-value">{{ stats.totalSessions }}</div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Total focus minutes</div>
            <div class="upnext-value">
              {{ Math.round(stats.totalFocusMinutes) }}
            </div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Average focus block</div>
            <div class="upnext-value">
              {{ Math.round(stats.averageFocusBlock) }} min
            </div>
          </div>
        </div> -->
      </section>

      <aside class="focus-card session-card">
        <h2 class="card-title">Session Overview</h2>

        <div class="upnext">
          <div class="upnext-item">
            <div class="upnext-label">Session title</div>
            <div class="upnext-value">{{ session?.title }}</div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Total planned time</div>
            <div class="upnext-value">{{ totalMinutes }} min</div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Completed time</div>
            <div class="upnext-value">{{ completedMinutes }} min</div>
          </div>
        </div>

        <h3 class="upnext-title">Activity Queue</h3>

        <ul class="queue-list">
          <li
            v-for="(activity, index) in sortedActivities"
            :key="activity.sessionActivityId"
            class="queue-item"
            :class="{
              current: index === currentIndex,
              done: activity.isCompleted,
            }"
          >
            <div>
              <div class="queue-name">{{ activity.activityName }}</div>
              <div class="queue-meta">{{ activity.durationMinutes }} min</div>
            </div>

            <div class="queue-status">
              <span v-if="activity.isCompleted">Completed</span>
              <span v-else-if="index === currentIndex">Current</span>
              <span v-else>Not Completed</span>
            </div>
          </li>
        </ul>

        <div class="locked">
          Focus Mode follows the activity order you created in Edit Session.
        </div>
      </aside>
    </div>
  </main>
</template>

<style scoped>
.focus-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.focus-header {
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
  grid-template-columns: 1.15fr 0.85fr;
  gap: 22px;
  align-items: start;
}

@media (max-width: 980px) {
  .focus-layout {
    grid-template-columns: 1fr;
  }
}

.focus-card {
  border-radius: 18px;
  padding: 22px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: #ffffff;
}

.timer-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.pill {
  display: inline-block;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-weight: 800;
  color: #ffffff;
}

.subtle {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
}

.cycle-box {
  text-align: right;
}

.cycle-num {
  font-weight: 900;
  font-size: 20px;
  color: #ffffff;
}

.activity-heading {
  margin-bottom: 12px;
}

.activity-title {
  margin: 0;
  font-size: 28px;
  font-weight: 900;
  color: #ffffff;
}

.activity-note {
  margin-top: 8px;
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.5;
}

.time {
  font-size: clamp(64px, 10vw, 88px);
  font-weight: 900;
  letter-spacing: -0.04em;
  margin: 8px 0 14px;
  line-height: 1;
  color: #ffffff;
}

.progress {
  height: 10px;
  background: rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: rgba(255, 255, 255, 0.78);
  border-radius: 999px;
}

.progress-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-weight: 700;
  color: #ffffff;
}

.actions {
  display: flex;
  gap: 10px;
  margin: 16px 0 12px;
  flex-wrap: wrap;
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

.btn-primary:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-primary:disabled {
  opacity: 0.7;
  cursor: not-allowed;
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

.btn-ghost:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

.btn-ghost:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.tip-box {
  margin-top: 10px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  line-height: 1.6;
}

.card-title {
  margin: 0 0 14px;
  font-size: 24px;
  font-weight: 900;
  color: #ffffff;
}

.upnext {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

.upnext-item {
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.upnext-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 700;
}

.upnext-value {
  margin-top: 6px;
  font-weight: 900;
  font-size: 18px;
  color: #ffffff;
  word-break: break-word;
}

.upnext-title {
  margin: 18px 0 12px;
  font-size: 20px;
  font-weight: 900;
  color: #ffffff;
}

.queue-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 10px;
}

.queue-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.queue-item.current {
  border-color: rgba(255, 255, 255, 0.45);
}

.queue-item.done {
  opacity: 0.72;
}

.queue-name {
  font-weight: 900;
  color: #ffffff;
}

.queue-meta {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.queue-status {
  font-size: 13px;
  font-weight: 800;
  align-self: center;
  white-space: nowrap;
}

.locked {
  margin-top: 14px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.5;
}
</style>
