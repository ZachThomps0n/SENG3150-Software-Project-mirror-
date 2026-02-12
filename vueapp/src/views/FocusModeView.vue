<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from "vue";

type Phase = "focus" | "break";

const focusMinutes = ref<number>(25);
const breakMinutes = ref<number>(5);
const cyclesTotal = ref<number>(4);

const cycleIndex = ref<number>(1); // 1..cyclesTotal
const phase = ref<Phase>("focus");
const running = ref<boolean>(false);

const secondsLeft = ref<number>(focusMinutes.value * 60);
let timer: number | null = null;

const mmss = computed(() => {
  const m = Math.floor(secondsLeft.value / 60);
  const s = secondsLeft.value % 60;
  return `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
});

const phaseLabel = computed(() => (phase.value === "focus" ? "Focus block" : "Break"));
const upNextLabel = computed(() => (phase.value === "focus" ? "Next break" : "Next focus block"));
const upNextMinutes = computed(() => (phase.value === "focus" ? breakMinutes.value : focusMinutes.value));

const progressPct = computed(() => {
  const total = (phase.value === "focus" ? focusMinutes.value : breakMinutes.value) * 60;
  if (total <= 0) return 0;
  return Math.min(100, Math.max(0, Math.round(((total - secondsLeft.value) / total) * 100)));
});

function syncSecondsForPhase() {
  secondsLeft.value = (phase.value === "focus" ? focusMinutes.value : breakMinutes.value) * 60;
}

function start() {
  if (running.value) return;
  running.value = true;

  timer = window.setInterval(() => {
    if (secondsLeft.value > 0) {
      secondsLeft.value -= 1;
      return;
    }

    // phase finished -> switch phase
    if (phase.value === "focus") {
      phase.value = "break";
    } else {
      // break finished -> next cycle
      if (cycleIndex.value < cyclesTotal.value) {
        cycleIndex.value += 1;
        phase.value = "focus";
      } else {
        // completed all cycles
        stop();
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
  // skip current phase
  if (phase.value === "focus") {
    phase.value = "break";
    syncSecondsForPhase();
    return;
  }

  // skipping break goes to next focus cycle if available
  if (cycleIndex.value < cyclesTotal.value) {
    cycleIndex.value += 1;
    phase.value = "focus";
    syncSecondsForPhase();
  } else {
    stop();
  }
}

// If user changes settings while NOT running, update time immediately
watch([focusMinutes, breakMinutes], () => {
  if (!running.value) syncSecondsForPhase();
});

watch(cyclesTotal, () => {
  if (cycleIndex.value > cyclesTotal.value) cycleIndex.value = cyclesTotal.value;
});

onBeforeUnmount(() => stop());
</script>

<template>
  <main class="page focus">
    <header class="focus__header">
      <h1>Focus Mode</h1>
      <p>Work in focused blocks, then reset with short breaks.</p>
    </header>

    <div class="grid">
      <!-- LEFT: Timer card -->
      <section class="card timer-card">
        <div class="timer-card__top">
          <div>
            <div class="pill">{{ phaseLabel }}</div>
            <div class="subtle">Current cycle</div>
          </div>

          <div class="cycle">
            <div class="subtle">Cycle</div>
            <div class="cycle__num">{{ cycleIndex }}/{{ cyclesTotal }}</div>
          </div>
        </div>

        <div class="time">{{ mmss }}</div>

        <div class="progress">
          <div class="progress__bar" :style="{ width: progressPct + '%' }"></div>
        </div>
        <div class="progress__meta">
          <span>{{ progressPct }}%</span>
          <span v-if="running" class="subtle">Running…</span>
          <span v-else class="subtle">Paused</span>
        </div>

        <div class="actions">
          <button class="btn btn--ghost" type="button" @click="reset">Reset</button>
          <button
            class="btn btn--primary"
            type="button"
            @click="running ? stop() : start()"
          >
            {{ running ? "Pause" : "Start" }}
          </button>
          <button class="btn btn--ghost" type="button" @click="skip">Skip</button>
        </div>

        <div class="tip">
          <strong>Tip:</strong> Use breaks to stand up, drink water, or reset your eyes.
        </div>
      </section>

      <!-- RIGHT: Settings + Up Next -->
      <aside class="card settings-card">
        <h2>Timer Settings</h2>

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
            <div class="hint">Recommended: 25–50 minutes</div>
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
            <div class="hint">Recommended: 5–10 minutes</div>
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
          <div class="upnext__item">
            <div class="upnext__label">Next focus block</div>
            <div class="upnext__value">
             {{ focusMinutes }} min
            </div>
          </div>

          <div class="upnext__item">
            <div class="upnext__label">Next break</div>
            <div class="upnext__value">
              {{ breakMinutes }} min
            </div>
          </div>
        </div>

        <div class="locked" v-if="running">
          Settings are locked while the timer is running to avoid confusion.
        </div>
        <div class="locked" v-else>
          You can edit settings now. Press <strong>Start</strong> when ready.
        </div>
      </aside>
    </div>
  </main>
</template>

<style scoped>
/* Matches your dashboard vibe: big spacing + readable text on blue */
.focus__header h1 {
  margin: 0 0 6px;
  font-size: 40px;
  letter-spacing: -0.02em;
  color: #ffffff;
}

.focus__header p {
  margin: 0 0 16px;
  color: rgba(255, 255, 255, 0.85);
}

.grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 18px; /* space between columns */
  align-items: start;
}

@media (max-width: 980px) {
  .grid {
    grid-template-columns: 1fr;
  }
}

/* Card baseline (works with your existing .card too) */
.card {
  border-radius: 18px;
  padding: 18px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(6px);
  color: #ffffff;
}

.timer-card__top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.pill {
  display: inline-block;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-weight: 700;
}

.subtle {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
}

.cycle__num {
  font-weight: 800;
  font-size: 18px;
}

.time {
  font-size: 88px;
  font-weight: 900;
  letter-spacing: -0.04em;
  margin: 8px 0 12px;
}

.progress {
  height: 10px;
  background: rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  overflow: hidden;
}

.progress__bar {
  height: 100%;
  background: rgba(255, 255, 255, 0.75);
  border-radius: 999px;
}

.progress__meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-weight: 700;
}

.actions {
  display: flex;
  gap: 10px;
  margin: 14px 0 10px;
  flex-wrap: wrap;
}

.btn {
  padding: 10px 14px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  cursor: pointer;
  font-weight: 800;
}

.btn--primary {
  background: #ffffff;
  color: #0b3a8a;
  border-color: transparent;
}

.btn--primary:hover {
  filter: brightness(0.95);
}

.btn--ghost {
  background: rgba(255, 255, 255, 0.08);
  color: #ffffff;
}

.btn--ghost:hover {
  background: rgba(255, 255, 255, 0.14);
}

.tip {
  margin-top: 10px;
  padding: 12px 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.10);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

/* Settings card */
.settings-card h2 {
  margin: 0 0 10px;
  font-size: 22px;
}

.form {
  display: grid;
  gap: 12px;
}

.field label {
  display: block;
  font-weight: 800;
  margin-bottom: 6px;
}

.field input {
  width: 100%;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.10);
  color: #ffffff;
}

.field input:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.hint {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.75);
}

.upnext-title {
  margin: 16px 0 10px;
  font-size: 18px;
}

.upnext {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.upnext__item {
  padding: 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.10);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.upnext__label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 700;
}

.upnext__value {
  margin-top: 6px;
  font-weight: 900;
  font-size: 18px;
}

.locked {
  margin-top: 12px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}
</style>