<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";

type Phase = "focus" | "break";

const focusMinutes = ref<number>(25);
const breakMinutes = ref<number>(5);
const cyclesTotal = ref<number>(4);

const cycleIndex = ref<number>(1);
const phase = ref<Phase>("focus");
const running = ref<boolean>(false);

const secondsLeft = ref<number>(focusMinutes.value * 60);
let timer: number | null = null;

const stats = ref({
  totalSessions: 0,
  totalFocusMinutes: 0,
  averageFocusBlock: 0,
});

const mmss = computed(() => {
  const m = Math.floor(secondsLeft.value / 60);
  const s = secondsLeft.value % 60;
  return `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
});

const phaseLabel = computed(() =>
  phase.value === "focus" ? "Focus Block" : "Break"
);

const progressPct = computed(() => {
  const total =
    (phase.value === "focus" ? focusMinutes.value : breakMinutes.value) * 60;
  if (total <= 0) return 0;
  return Math.min(
    100,
    Math.max(0, Math.round(((total - secondsLeft.value) / total) * 100))
  );
});

function getStoredUserId(): number | null {
  const raw = localStorage.getItem("studybuddy_user");
  if (!raw) return null;
  const user = JSON.parse(raw);
  return user.userId ?? null;
}

async function loadFocusStats() {
  const userId = getStoredUserId();
  if (!userId) return;

  try {
    const res = await fetch(`http://localhost:8080/api/focus/stats/${userId}`);
    if (!res.ok) throw new Error("Failed to load focus stats.");
    stats.value = await res.json();
  } catch (err) {
    console.error(err);
  }
}

async function saveCompletedSession() {
  const userId = getStoredUserId();
  if (!userId) return;

  const now = new Date();
  const totalDuration = (focusMinutes.value + breakMinutes.value) * cyclesTotal.value;
  const start = new Date(now.getTime() - totalDuration * 60000);

  try {
    const res = await fetch("http://localhost:8080/api/focus/sessions", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        userId,
        courseId: null,
        title: "Focus Mode Session",
        focusTime: focusMinutes.value,
        breakTime: breakMinutes.value,
        startTime: start.toISOString().slice(0, 19),
        endTime: now.toISOString().slice(0, 19),
        durationMinutes: totalDuration,
      }),
    });

    if (!res.ok) throw new Error("Failed to save session.");

    await loadFocusStats();
  } catch (err) {
    console.error(err);
  }
}

function syncSecondsForPhase() {
  secondsLeft.value =
    (phase.value === "focus" ? focusMinutes.value : breakMinutes.value) * 60;
}

function start() {
  if (running.value) return;
  running.value = true;

  timer = window.setInterval(async () => {
    if (secondsLeft.value > 0) {
      secondsLeft.value -= 1;
      return;
    }

    if (phase.value === "focus") {
      phase.value = "break";
    } else {
      if (cycleIndex.value < cyclesTotal.value) {
        cycleIndex.value += 1;
        phase.value = "focus";
      } else {
        stop();
        await saveCompletedSession();
        return;
      }
    }

    syncSecondsForPhase();
  }, 1000);
}

function stop() {
  running.value = false;
  if (timer !== null) {
    window.clearInterval(timer);
    timer = null;
  }
}

function reset() {
  stop();
  phase.value = "focus";
  cycleIndex.value = 1;
  syncSecondsForPhase();
}

function skip() {
  if (phase.value === "focus") {
    phase.value = "break";
    syncSecondsForPhase();
    return;
  }

  if (cycleIndex.value < cyclesTotal.value) {
    cycleIndex.value += 1;
    phase.value = "focus";
    syncSecondsForPhase();
  } else {
    stop();
  }
}

watch([focusMinutes, breakMinutes], () => {
  if (!running.value) syncSecondsForPhase();
});

watch(cyclesTotal, () => {
  if (cycleIndex.value > cyclesTotal.value) cycleIndex.value = cyclesTotal.value;
});

onMounted(() => {
  loadFocusStats();
});

onBeforeUnmount(() => stop());
</script>

<template>
  <main class="page focus-page">
    <header class="focus-header">
      <h1 class="page-title">Focus Mode</h1>
      <p class="page-subtitle">
        Work in focused blocks, then reset with short breaks.
      </p>
    </header>

    <div class="focus-layout">
      <section class="focus-card timer-card">
        <div class="timer-top">
          <div>
            <div class="pill">{{ phaseLabel }}</div>
            <div class="subtle">Current cycle</div>
          </div>

          <div class="cycle-box">
            <div class="subtle">Cycle</div>
            <div class="cycle-num">{{ cycleIndex }}/{{ cyclesTotal }}</div>
          </div>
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
          <button class="btn-ghost" type="button" @click="reset">Reset</button>
          <button class="btn-primary" type="button" @click="running ? stop() : start()">
            {{ running ? "Pause" : "Start" }}
          </button>
          <button class="btn-ghost" type="button" @click="skip">Skip</button>
        </div>

        <div class="tip-box">
          <strong>Tip:</strong> Use breaks to stand up, drink water, or rest your eyes.
        </div>
      </section>

      <aside class="focus-card settings-card">
        <h2 class="card-title">Timer Settings</h2>

        <div class="form">
          <div class="field">
            <label for="focusMin">Focus time (minutes)</label>
            <input
              id="focusMin"
              type="number"
              min="1"
              max="180"
              step="1"
              v-model.number="focusMinutes"
              :disabled="running"
            />
            <div class="hint">Recommended: 25-50 minutes</div>
          </div>

          <div class="field">
            <label for="breakMin">Break time (minutes)</label>
            <input
              id="breakMin"
              type="number"
              min="1"
              max="60"
              step="1"
              v-model.number="breakMinutes"
              :disabled="running"
            />
            <div class="hint">Recommended: 5-10 minutes</div>
          </div>

          <div class="field">
            <label for="cycles">Number of cycles</label>
            <input
              id="cycles"
              type="number"
              min="1"
              max="12"
              step="1"
              v-model.number="cyclesTotal"
              :disabled="running"
            />
            <div class="hint">A full set helps avoid burnout</div>
          </div>
        </div>

        <h3 class="upnext-title">Up Next</h3>

        <div class="upnext">
          <div class="upnext-item">
            <div class="upnext-label">Next focus block</div>
            <div class="upnext-value">{{ focusMinutes }} min</div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Next break</div>
            <div class="upnext-value">{{ breakMinutes }} min</div>
          </div>
        </div>

        <h3 class="upnext-title">Focus Stats</h3>

        <div class="upnext">
          <div class="upnext-item">
            <div class="upnext-label">Sessions completed</div>
            <div class="upnext-value">{{ stats.totalSessions }}</div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Total focus minutes</div>
            <div class="upnext-value">{{ Math.round(stats.totalFocusMinutes) }}</div>
          </div>

          <div class="upnext-item">
            <div class="upnext-label">Average focus block</div>
            <div class="upnext-value">{{ Math.round(stats.averageFocusBlock) }} min</div>
          </div>
        </div>

        <div class="locked">
          <span v-if="running">
            Settings are locked while the timer is running to avoid confusion.
          </span>
          <span v-else>
            You can edit settings now. Press <strong>Start</strong> when ready.
          </span>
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
}

.focus-layout {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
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

.time {
  font-size: 88px;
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
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
  cursor: pointer;
  transition: background 0.15s ease, transform 0.15s ease;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

.tip-box {
  margin-top: 10px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  line-height: 1.6;
}

.settings-card h2 {
  margin: 0 0 14px;
  font-size: 24px;
  font-weight: 900;
  color: #ffffff;
}

.form {
  display: grid;
  gap: 14px;
}

.field label {
  display: block;
  font-weight: 800;
  margin-bottom: 8px;
  color: #ffffff;
}

.field input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(0, 0, 0, 0.12);
  color: #ffffff;
  outline: none;
}

.field input:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.field input:focus {
  border-color: rgba(255, 255, 255, 0.35);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.06);
}

.hint {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.75);
}

.upnext-title {
  margin: 18px 0 12px;
  font-size: 20px;
  font-weight: 900;
  color: #ffffff;
}

.upnext {
  display: grid;
  grid-template-columns: 1fr 1fr;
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
}

.locked {
  margin-top: 14px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.5;
}
</style>

