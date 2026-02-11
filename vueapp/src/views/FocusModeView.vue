<template>
  <main class="page">
    <header class="header">
      <div>
        <h1>Focus Mode</h1>
        <p class="muted">Work in focused blocks, then reset with short breaks.</p>
      </div>

      <div class="pill" :class="mode === 'focus' ? 'pill--focus' : 'pill--break'">
        {{ modeLabel }}
      </div>
    </header>

    <section class="grid">
      <!-- Timer Card -->
      <div class="card timerCard">
        <div class="timerTop">
          <div class="task">
            <div class="task__label">Current block</div>
            <div class="task__name">{{ currentTask }}</div>
          </div>

          <div class="cycle">
            <div class="cycle__label">Cycle</div>
            <div class="cycle__value">{{ cycle }}/{{ totalCycles }}</div>
          </div>
        </div>

        <div class="time">{{ formattedTime }}</div>

        <div class="progressWrap" aria-label="Progress bar">
          <div class="progressTrack">
            <div class="progressFill" :style="{ width: progressPercent + '%' }"></div>
          </div>
          <div class="progressText">{{ progressPercent.toFixed(0) }}%</div>
        </div>

        <div class="controls">
          <button class="btn btn--ghost" type="button" @click="resetTimer">Reset</button>

          <button
            class="btn btn--primary"
            type="button"
            @click="toggleRun"
          >
            {{ isRunning ? "Pause" : (hasStarted ? "Resume" : "Start") }}
          </button>

          <button class="btn btn--ghost" type="button" @click="skipBlock">
            Skip
          </button>
        </div>

        <div class="hint">
          <strong>Tip:</strong> Use breaks to stand up, drink water, or reset your eyes.
        </div>
      </div>

      <!-- Settings Card -->
      <div class="card settingsCard">
        <h2>Timer Settings</h2>

        <div class="row">
          <label class="label" for="focus">Focus time (minutes)</label>
          <input
            id="focus"
            class="input"
            type="number"
            min="5"
            max="120"
            step="1"
            v-model.number="focusMinutes"
            :disabled="isRunning"
          />
        </div>

        <div class="row">
          <label class="label" for="break">Break time (minutes)</label>
          <input
            id="break"
            class="input"
            type="number"
            min="1"
            max="30"
            step="1"
            v-model.number="breakMinutes"
            :disabled="isRunning"
          />
        </div>

        <div class="row">
          <label class="label" for="cycles">Number of cycles</label>
          <input
            id="cycles"
            class="input"
            type="number"
            min="1"
            max="10"
            step="1"
            v-model.number="totalCycles"
            :disabled="isRunning"
          />
        </div>

        <div class="divider"></div>

        <h2>Up Next</h2>
        <div class="next">
          <div class="next__item">
            <div class="next__label">Next focus block</div>
            <div class="next__value">{{ focusMinutes }} min</div>
          </div>
          <div class="next__item">
            <div class="next__label">Next break</div>
            <div class="next__value">{{ breakMinutes }} min</div>
          </div>
        </div>

        <p class="note">
          Settings are locked while the timer is running to avoid confusion.
        </p>
      </div>
    </section>
  </main>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from "vue";

/**
 * Simple Focus/Break timer
 * - Focus mode: counts down focusMinutes
 * - Break mode: counts down breakMinutes
 * - Auto-switches between modes
 * - Tracks cycles
 */

const focusMinutes = ref(25);
const breakMinutes = ref(5);
const totalCycles = ref(4);

const mode = ref("focus"); // "focus" | "break"
const cycle = ref(1);

const isRunning = ref(false);
const hasStarted = ref(false);

const currentTask = ref("Practice Questions"); // later: pass from plan/session data

const remainingSeconds = ref(focusMinutes.value * 60);
let intervalId = null;

const modeLabel = computed(() => (mode.value === "focus" ? "Focus" : "Break"));

const totalSecondsForMode = computed(() =>
  mode.value === "focus" ? focusMinutes.value * 60 : breakMinutes.value * 60
);

const formattedTime = computed(() => {
  const mins = Math.floor(remainingSeconds.value / 60);
  const secs = remainingSeconds.value % 60;
  const mm = String(mins).padStart(2, "0");
  const ss = String(secs).padStart(2, "0");
  return `${mm}:${ss}`;
});

const progressPercent = computed(() => {
  const total = totalSecondsForMode.value;
  if (total <= 0) return 0;
  const done = total - remainingSeconds.value;
  return Math.min(100, Math.max(0, (done / total) * 100));
});

function startInterval() {
  if (intervalId) return;

  intervalId = setInterval(() => {
    if (remainingSeconds.value > 0) {
      remainingSeconds.value -= 1;
      return;
    }
    // Switch mode automatically when timer ends
    switchModeAuto();
  }, 1000);
}

function stopInterval() {
  if (!intervalId) return;
  clearInterval(intervalId);
  intervalId = null;
}

function toggleRun() {
  hasStarted.value = true;
  isRunning.value = !isRunning.value;
  if (isRunning.value) startInterval();
  else stopInterval();
}

function resetTimer() {
  stopInterval();
  isRunning.value = false;
  hasStarted.value = false;
  mode.value = "focus";
  cycle.value = 1;
  remainingSeconds.value = focusMinutes.value * 60;
}

function skipBlock() {
  // immediately end current mode and move to next
  switchModeAuto(true);
}

function switchModeAuto(isSkip = false) {
  // If break is finishing, we move to next cycle focus
  if (mode.value === "break") {
    if (cycle.value < totalCycles.value) {
      cycle.value += 1;
      mode.value = "focus";
      remainingSeconds.value = focusMinutes.value * 60;
    } else {
      // session finished
      stopInterval();
      isRunning.value = false;
      // keep mode on focus, but show 00:00
      remainingSeconds.value = 0;
    }
    return;
  }

  // Focus finishing -> switch to break
  mode.value = "break";
  remainingSeconds.value = breakMinutes.value * 60;

  // If user skipped and breakMinutes is 0 (shouldn't happen due to min=1), protect:
  if (remainingSeconds.value < 0) remainingSeconds.value = 0;
}

// Keep remainingSeconds in sync when settings change (only if not running)
watch([focusMinutes, breakMinutes], () => {
  if (isRunning.value) return;
  remainingSeconds.value =
    mode.value === "focus" ? focusMinutes.value * 60 : breakMinutes.value * 60;
});

// Clean up
onBeforeUnmount(() => stopInterval());
</script>

<style scoped>
.header{
  display:flex;
  align-items:flex-start;
  justify-content:space-between;
  gap: 14px;
  flex-wrap: wrap;
}

h1{ margin: 0 0 6px; }
.muted{ margin: 0; color: var(--muted); }

.pill{
  padding: 8px 12px;
  border-radius: 999px;
  font-weight: 950;
  border: 1px solid rgba(15,23,42,.10);
  background: #fff;
}
.pill--focus{
  color: var(--blue-800);
  background: rgba(37,99,235,.10);
  border-color: rgba(37,99,235,.22);
}
.pill--break{
  color: var(--blue-900);
  background: rgba(59,130,246,.08);
  border-color: rgba(59,130,246,.18);
}

.grid{
  margin-top: 16px;
  display:grid;
  gap: 14px;
  grid-template-columns: 1fr;
}
@media (min-width: 980px){
  .grid{ grid-template-columns: 1.2fr .8fr; }
}

.card{
  background: #fff;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  box-shadow: 0 12px 40px rgba(15,23,42,.06);
  padding: 16px;
}

.timerTop{
  display:flex;
  justify-content:space-between;
  align-items:flex-start;
  gap: 14px;
}

.task__label, .cycle__label{
  color: var(--muted);
  font-weight: 800;
  font-size: 12px;
  margin-bottom: 6px;
}
.task__name{
  font-weight: 950;
  font-size: 18px;
}
.cycle__value{
  font-weight: 950;
  font-size: 18px;
  color: var(--blue-900);
  text-align:right;
}

.time{
  font-weight: 1000;
  font-size: clamp(54px, 7vw, 76px);
  letter-spacing: -1px;
  margin: 18px 0 12px;
  color: var(--blue-900);
}

.progressWrap{
  display:flex;
  align-items:center;
  gap: 12px;
  margin-bottom: 14px;
}
.progressTrack{
  flex: 1;
  height: 12px;
  border-radius: 999px;
  background: rgba(15,23,42,.08);
  overflow:hidden;
}
.progressFill{
  height: 100%;
  background: linear-gradient(90deg, var(--blue-700), var(--blue-900));
  border-radius: 999px;
  width: 0%;
  transition: width .15s ease;
}
.progressText{
  width: 52px;
  text-align:right;
  font-weight: 900;
  color: var(--muted);
}

.controls{
  display:flex;
  gap: 10px;
  flex-wrap: wrap;
}

.btn{
  border-radius: 14px;
  padding: 10px 14px;
  font-weight: 950;
  cursor:pointer;
  border: 1px solid transparent;
}
.btn--primary{
  background: var(--blue-700);
  color:#fff;
}
.btn--primary:hover{ background: var(--blue-800); }
.btn--ghost{
  background: #fff;
  border-color: rgba(37,99,235,.25);
  color: var(--blue-800);
}
.btn--ghost:hover{ background: rgba(37,99,235,.06); }

.hint{
  margin-top: 14px;
  color: var(--muted);
  background: rgba(37,99,235,.06);
  border: 1px solid rgba(37,99,235,.14);
  padding: 12px;
  border-radius: 14px;
}

h2{ margin: 0 0 12px; color: var(--blue-900); }
.row{ margin-bottom: 12px; }
.label{
  display:block;
  font-weight: 900;
  margin-bottom: 6px;
}
.input{
  width: 100%;
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 10px 12px;
  font-size: 14px;
  outline: none;
}
.input:focus{
  border-color: rgba(37,99,235,.45);
  box-shadow: 0 0 0 4px rgba(37,99,235,.12);
}
.input:disabled{
  background: #f8fafc;
  color: #94a3b8;
}

.divider{
  height: 1px;
  background: var(--line);
  margin: 14px 0;
}

.next{
  display:grid;
  gap: 10px;
  grid-template-columns: 1fr 1fr;
}
.next__item{
  background: rgba(15,23,42,.03);
  border: 1px solid rgba(15,23,42,.06);
  border-radius: 14px;
  padding: 12px;
}
.next__label{
  color: var(--muted);
  font-weight: 800;
  font-size: 12px;
  margin-bottom: 6px;
}
.next__value{
  font-weight: 950;
  color: var(--blue-900);
}

.note{
  margin-top: 12px;
  color: var(--muted);
  font-size: 13px;
}
</style>