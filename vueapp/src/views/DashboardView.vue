<script setup lang="ts">
import { computed, ref } from "vue";

/* -------- Calendar state -------- */
const weekDays = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];

// Month being viewed (first day of month)
const currentMonth = ref(new Date());
currentMonth.value = new Date(
  currentMonth.value.getFullYear(),
  currentMonth.value.getMonth(),
  1
);

// Selected date defaults to today
const selectedDate = ref(new Date());

// Helpers
function isSameDay(a: Date, b: Date) {
  return (
    a.getFullYear() === b.getFullYear() &&
    a.getMonth() === b.getMonth() &&
    a.getDate() === b.getDate()
  );
}
function addDays(base: Date, days: number) {
  const d = new Date(base);
  d.setDate(d.getDate() + days);
  return d;
}
function dateKey(d: Date) {
  // Stable key: YYYY-MM-DD in local time
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
}

/* -------- Calendar labels -------- */
const monthLabel = computed(() =>
  new Intl.DateTimeFormat(undefined, { month: "long" }).format(currentMonth.value)
);
const yearLabel = computed(() => currentMonth.value.getFullYear());

/* -------- Calendar grid -------- */
type Cell = {
  date: Date;
  inMonth: boolean;
  isToday: boolean;
  isSelected: boolean;
  key: string;
};

const calendarCells = computed<Cell[]>(() => {
  const firstOfMonth = new Date(
    currentMonth.value.getFullYear(),
    currentMonth.value.getMonth(),
    1
  );

  // JS getDay(): Sun=0..Sat=6 → convert to Mon=0..Sun=6
  const jsDay = firstOfMonth.getDay();
  const mondayIndex = (jsDay + 6) % 7;

  const gridStart = addDays(firstOfMonth, -mondayIndex);
  const today = new Date();

  const cells: Cell[] = [];
  for (let i = 0; i < 42; i++) {
    const d = addDays(gridStart, i);
    const inMonth =
      d.getFullYear() === firstOfMonth.getFullYear() &&
      d.getMonth() === firstOfMonth.getMonth();

    cells.push({
      date: d,
      inMonth,
      isToday: isSameDay(d, today),
      isSelected: isSameDay(d, selectedDate.value),
      key: dateKey(d),
    });
  }
  return cells;
});

function prevMonth() {
  currentMonth.value = new Date(
    currentMonth.value.getFullYear(),
    currentMonth.value.getMonth() - 1,
    1
  );
}
function nextMonth() {
  currentMonth.value = new Date(
    currentMonth.value.getFullYear(),
    currentMonth.value.getMonth() + 1,
    1
  );
}
function selectDay(d: Date) {
  selectedDate.value = new Date(d);
}

/* -------- Sessions (in-memory for now) -------- */
type Session = {
  id: string;
  dateKey: string; // YYYY-MM-DD
  title: string;
  focusMinutes: number;
  breakMinutes: number;
  cycles: number;
};

const sessions = ref<Session[]>([
  {
    id: "s1",
    dateKey: dateKey(new Date()),
    title: "COMP2230 Practice Questions",
    focusMinutes: 25,
    breakMinutes: 5,
    cycles: 4,
  },
  {
    id: "s2",
    dateKey: dateKey(new Date()),
    title: "Assignment Prep",
    focusMinutes: 50,
    breakMinutes: 10,
    cycles: 2,
  },
]);

/* Selected day sessions + stats */
const selectedKey = computed(() => dateKey(selectedDate.value));

const selectedDaySessions = computed(() =>
  sessions.value.filter((s) => s.dateKey === selectedKey.value)
);

const selectedDayStats = computed(() => {
  const list = selectedDaySessions.value;
  const count = list.length;

  // total focus minutes = focusMinutes * cycles (per session)
  const totalFocus = list.reduce((sum, s) => sum + s.focusMinutes * s.cycles, 0);

  // total planned time includes breaks too (optional, but useful)
  const totalPlanned = list.reduce(
    (sum, s) => sum + (s.focusMinutes + s.breakMinutes) * s.cycles,
    0
  );

  return { count, totalFocus, totalPlanned };
});

const selectedLabel = computed(() =>
  new Intl.DateTimeFormat(undefined, {
    weekday: "long",
    day: "2-digit",
    month: "long",
    year: "numeric",
  }).format(selectedDate.value)
);

/* -------- Add session UI -------- */
const showAdd = ref(false);
const formTitle = ref("");
const formFocus = ref(25);
const formBreak = ref(5);
const formCycles = ref(4);

function openAdd() {
  showAdd.value = true;
  // sensible defaults for focus mode
  formTitle.value = "";
  formFocus.value = 25;
  formBreak.value = 5;
  formCycles.value = 4;
}

function cancelAdd() {
  showAdd.value = false;
}

function addSession() {
  const title = formTitle.value.trim() || "New Study Session";
  const focus = Math.max(5, Math.min(180, Number(formFocus.value) || 25));
  const brk = Math.max(0, Math.min(60, Number(formBreak.value) || 5));
  const cyc = Math.max(1, Math.min(12, Number(formCycles.value) || 1));

  sessions.value.unshift({
    id: crypto.randomUUID?.() ?? `s-${Date.now()}`,
    dateKey: selectedKey.value,
    title,
    focusMinutes: focus,
    breakMinutes: brk,
    cycles: cyc,
  });

  showAdd.value = false;
}

function deleteSession(id: string) {
  sessions.value = sessions.value.filter((s) => s.id !== id);
}
</script>

<template>
  <main class="page dashboard-page">
    <h1 class="title">Dashboard</h1>

    <div class="dash-layout">
      <!-- LEFT column -->
      <div class="left-col">
        <section class="card dash-card">
          <h2 class="card-title">Start a new session</h2>
          <p class="card-subtitle">
            Create a structured study session using approved activities.
          </p>
          <button class="btn-primary" type="button">New Session</button>
        </section>

        <section class="card dash-card">
          <h2 class="card-title">Saved plans</h2>
          <ul class="list">
            <li>COMP2230 Revision (60 mins)</li>
            <li>Assignment Prep (90 mins)</li>
            <li>Exam Practice (45 mins)</li>
          </ul>
        </section>

        <!-- Selected day stats (replaces "Today") -->
        <section class="card dash-card">
          <h2 class="card-title">Selected day</h2>
          <p class="muted"><strong>Date:</strong> {{ selectedLabel }}</p>
          <p class="muted"><strong>Sessions:</strong> {{ selectedDayStats.count }}</p>
          <p class="muted"><strong>Focus time:</strong> {{ selectedDayStats.totalFocus }} mins</p>
          <p class="muted"><strong>Total planned:</strong> {{ selectedDayStats.totalPlanned }} mins</p>
        </section>

        <!-- My Files -->
        <section class="card dash-card files-card">
          <h2 class="card-title">My Files</h2>
          <div class="files-box">
            <p class="files-text">
              This will contain PDF views of their documents <br />
              (e.g. Flash cards, quizzes, notes, etc.)
            </p>
          </div>
        </section>
      </div>

      <!-- RIGHT column -->
      <div class="right-col">
        <!-- Calendar + session list -->
        <section class="card dash-card calendar-card">
          <div class="calendar-top">
            <div class="calendar-header">
              <button class="cal-nav" type="button" @click="prevMonth" aria-label="Previous month">‹</button>

              <div class="calendar-month">
                <div class="calendar-month__name">{{ monthLabel }}</div>
                <div class="calendar-month__year">{{ yearLabel }}</div>
              </div>

              <button class="cal-nav" type="button" @click="nextMonth" aria-label="Next month">›</button>
            </div>

            <button class="btn-primary addBtn" type="button" @click="openAdd">
              + Add session
            </button>
          </div>

          <div class="calendar-weekdays">
            <div v-for="d in weekDays" :key="d" class="weekday">{{ d }}</div>
          </div>

          <div class="calendar-grid">
            <button
              v-for="cell in calendarCells"
              :key="cell.key"
              type="button"
              class="day"
              :class="{
                active: cell.isSelected,
                today: cell.isToday,
                outside: !cell.inMonth,
                hasSession: sessions.some(s => s.dateKey === cell.key)
              }"
              @click="selectDay(cell.date)"
              :aria-label="cell.key"
            >
              <span class="dayNum">{{ cell.date.getDate() }}</span>
              <span v-if="sessions.some(s => s.dateKey === cell.key)" class="dot" />
            </button>
          </div>

          <p class="calendar-selected">Selected: {{ selectedLabel }}</p>

          <!-- Sessions list for selected day -->
          <div class="sessionList">
            <div class="sessionList__title">Sessions for this day</div>

            <div v-if="selectedDaySessions.length === 0" class="empty">
              No sessions yet. Click “+ Add session”.
            </div>

            <div v-else class="sessionItems">
              <article v-for="s in selectedDaySessions" :key="s.id" class="sessionItem">
                <div class="sessionItem__main">
                  <div class="sessionItem__name">{{ s.title }}</div>
                  <div class="sessionItem__meta">
                    Focus {{ s.focusMinutes }}m · Break {{ s.breakMinutes }}m · Cycles {{ s.cycles }}
                  </div>
                </div>

                <button class="deleteBtn" type="button" @click="deleteSession(s.id)">
                  Remove
                </button>
              </article>
            </div>
          </div>

          <!-- Add session inline modal -->
          <div v-if="showAdd" class="modalOverlay" @click.self="cancelAdd">
            <div class="modal">
              <h3 class="modal__title">Add session ({{ selectedKey }})</h3>

              <label class="field">
                <span class="field__label">Title</span>
                <input class="field__input" v-model="formTitle" placeholder="e.g. COMP2230 Revision" />
              </label>

              <div class="fieldRow">
                <label class="field">
                  <span class="field__label">Focus (minutes)</span>
                  <input class="field__input" type="number" v-model="formFocus" min="5" max="180" />
                </label>

                <label class="field">
                  <span class="field__label">Break (minutes)</span>
                  <input class="field__input" type="number" v-model="formBreak" min="0" max="60" />
                </label>

                <label class="field">
                  <span class="field__label">Cycles</span>
                  <input class="field__input" type="number" v-model="formCycles" min="1" max="12" />
                </label>
              </div>

              <div class="modal__actions">
                <button class="btn-ghost" type="button" @click="cancelAdd">Cancel</button>
                <button class="btn-primary" type="button" @click="addSession">Save</button>
              </div>
            </div>
          </div>
        </section>

        <!-- Subjects under calendar -->
        <section class="card dash-card">
          <h2 class="card-title">Subjects</h2>

          <div class="subjects-grid">
            <div class="subject-card">
              <h3>Subject 1</h3>
              <div class="subject-actions">
                <button class="btn-ghost" type="button">Course Dates</button>
                <button class="btn-ghost" type="button">Course Content</button>
              </div>
            </div>

            <div class="subject-card">
              <h3>Subject 2</h3>
              <div class="subject-actions">
                <button class="btn-ghost" type="button">Course Dates</button>
                <button class="btn-ghost" type="button">Course Content</button>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  </main>
</template>

<style scoped>
/* Blue theme + white text */
.dashboard-page {
  min-height: calc(100vh - 120px);
  padding-top: 24px;
  color: #fff;
}
.title {
  margin: 0 0 18px;
  color: #fff;
}

/* Layout spacing */
.dash-layout {
  display: grid;
  gap: 22px;
}
@media (min-width: 980px) {
  .dash-layout {
    grid-template-columns: 1.05fr 0.95fr;
    gap: 34px;
    align-items: start;
  }
}
.left-col,
.right-col {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

/* Cards */
.dash-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
  border-radius: 16px;
  padding: 18px;
}

.card-title {
  margin: 0 0 8px;
  color: #fff;
}
.card-subtitle {
  margin: 0 0 12px;
  color: rgba(255, 255, 255, 0.86);
}
.muted {
  color: rgba(255, 255, 255, 0.86);
}

.list {
  margin: 0;
  padding-left: 18px;
  color: rgba(255, 255, 255, 0.9);
}

/* Buttons */
.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 10px;
  padding: 10px 14px;
  font-weight: 800;
  cursor: pointer;
}
.btn-primary:hover {
  background: #e5e7eb;
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 10px;
  padding: 10px 12px;
  cursor: pointer;
  font-weight: 700;
}
.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.28);
}

/* My Files */
.files-card {
  padding-bottom: 22px;
}
.files-box {
  margin-top: 10px;
  border-radius: 14px;
  padding: 22px;
  background: rgba(0, 0, 0, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.16);
  min-height: 160px;
  display: grid;
  place-items: center;
}
.files-text {
  margin: 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.86);
  line-height: 1.4;
}

/* Calendar top row */
.calendar-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}
.addBtn {
  white-space: nowrap;
  padding: 10px 12px;
}

/* Calendar */
.calendar-header {
  display: grid;
  grid-template-columns: 40px 1fr 40px;
  align-items: center;
  gap: 10px;
  margin-bottom: 0;
}
.cal-nav {
  height: 36px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  font-size: 18px;
  cursor: pointer;
}
.cal-nav:hover {
  background: rgba(255, 255, 255, 0.22);
}

.calendar-month {
  text-align: center;
}
.calendar-month__name {
  font-weight: 900;
  color: #fff;
}
.calendar-month__year {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.86);
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 8px;
}
.weekday {
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}
.day {
  height: 46px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.10);
  color: #fff;
  cursor: pointer;
  font-weight: 800;
  position: relative;
  display: grid;
  place-items: center;
}
.day:hover {
  background: rgba(255, 255, 255, 0.22);
}
.day.active {
  background: #ffffff;
  color: #1e3a8a;
}
.day.today {
  outline: 2px solid rgba(255, 255, 255, 0.85);
  outline-offset: 2px;
}
.day.outside {
  opacity: 0.45;
}
.day.hasSession .dot {
  position: absolute;
  bottom: 6px;
  width: 6px;
  height: 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.85);
}
.day.active.hasSession .dot {
  background: rgba(30, 58, 138, 0.85);
}
.dayNum {
  line-height: 1;
}

.calendar-selected {
  margin: 12px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.86);
}

/* Session list */
.sessionList {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid rgba(255, 255, 255, 0.18);
}
.sessionList__title {
  font-weight: 900;
  margin-bottom: 10px;
}
.empty {
  color: rgba(255, 255, 255, 0.86);
  padding: 10px 0;
}
.sessionItems {
  display: grid;
  gap: 10px;
}
.sessionItem {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}
.sessionItem__name {
  font-weight: 900;
}
.sessionItem__meta {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.86);
}
.deleteBtn {
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.20);
  color: #fff;
  border-radius: 12px;
  padding: 8px 10px;
  cursor: pointer;
  font-weight: 800;
  height: fit-content;
}
.deleteBtn:hover {
  background: rgba(255, 255, 255, 0.24);
}

/* Modal */
.modalOverlay {
  position: fixed;
  inset: 0;
  background: rgba(2, 8, 23, 0.65);
  display: grid;
  place-items: center;
  padding: 16px;
  z-index: 999;
}
.modal {
  width: min(720px, 100%);
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 18px;
  padding: 18px;
  backdrop-filter: blur(10px);
}
.modal__title {
  margin: 0 0 14px;
  color: #fff;
}
.field {
  display: grid;
  gap: 6px;
  margin-bottom: 12px;
}
.field__label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.86);
  font-weight: 800;
}
.field__input {
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(0, 0, 0, 0.16);
  color: #fff;
  padding: 10px 12px;
  outline: none;
}
.field__input::placeholder {
  color: rgba(255, 255, 255, 0.55);
}
.fieldRow {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}
@media (max-width: 700px) {
  .fieldRow {
    grid-template-columns: 1fr;
  }
}
.modal__actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
}

/* Subjects */
.subjects-grid {
  display: grid;
  gap: 12px;
}
.subject-card {
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 14px;
  padding: 14px;
}
.subject-card h3 {
  margin: 0 0 10px;
  color: #fff;
}
.subject-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
</style>