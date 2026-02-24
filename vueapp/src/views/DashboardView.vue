<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter } from "vue-router";

// File and store stuff:  stores for files + subjects are imported here to show recent items on dashboard. Later, we can move this logic to a separate "dashboardStore" if it gets too complex.

import { useFilesStore } from "../store/filesStore";
import { useSubjectsStore } from "../store/subjectsStore";

const router = useRouter();
const filesStore = useFilesStore();
const subjectsStore = useSubjectsStore();

// shows only a few items on dashboard
const dashboardFiles = computed(() => filesStore.recentFiles.slice(0, 3));
const dashboardSubjects = computed(() => subjectsStore.subjects.slice(0, 2));
import AddFile from "@/components/AddFile.vue";
import FileOverview from "./FileOverview.vue";

/* -------- Calendar state -------- */
const weekDays = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];

// Month being viewed (first day of month)
const currentMonth = ref(new Date());
currentMonth.value = new Date(
  currentMonth.value.getFullYear(),
  currentMonth.value.getMonth(),
  1,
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
  new Intl.DateTimeFormat(undefined, { month: "long" }).format(
    currentMonth.value,
  ),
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
    1,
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
    1,
  );
}
function nextMonth() {
  currentMonth.value = new Date(
    currentMonth.value.getFullYear(),
    currentMonth.value.getMonth() + 1,
    1,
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
  sessions.value.filter((s) => s.dateKey === selectedKey.value),
);

const selectedDayStats = computed(() => {
  const list = selectedDaySessions.value;
  const count = list.length;

  // total focus minutes = focusMinutes * cycles (per session)
  const totalFocus = list.reduce(
    (sum, s) => sum + s.focusMinutes * s.cycles,
    0,
  );

  // total planned time includes breaks too (optional, but useful)
  const totalPlanned = list.reduce(
    (sum, s) => sum + (s.focusMinutes + s.breakMinutes) * s.cycles,
    0,
  );

  return { count, totalFocus, totalPlanned };
});

const selectedLabel = computed(() =>
  new Intl.DateTimeFormat(undefined, {
    weekday: "long",
    day: "2-digit",
    month: "long",
    year: "numeric",
  }).format(selectedDate.value),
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
          <button
            class="btn-primary"
            type="button"
            @click="router.push('/sessions/new')"
          >
            New Session
          </button>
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
          <p class="muted">
            <strong>Sessions:</strong> {{ selectedDayStats.count }}
          </p>
          <p class="muted">
            <strong>Focus time:</strong> {{ selectedDayStats.totalFocus }} mins
          </p>
          <p class="muted">
            <strong>Total planned:</strong>
            {{ selectedDayStats.totalPlanned }} mins
          </p>
        </section>

        <!-- My Files (now shows names but still “dashboard-style”) -->
        <section class="card dash-card files-card">
          <div class="card-head">
            <h2 class="card-title">My Files</h2>
            <button
              class="link-pill"
              type="button"
              @click="router.push('/files')"
            >
              View all
            </button>
          </div>

          <div class="files-box">
            <template v-if="dashboardFiles.length === 0">
              <p class="files-text">
                No files uploaded yet.<br />
                Add your notes, quizzes, flashcards, or PDFs in
                <strong>Files</strong>.
              </p>
              <button
                class="btn-ghost small"
                type="button"
                @click="router.push('/files')"
              >
                Go to Files
              </button>
            </template>

            <template v-else>
              <ul class="mini-list">
                <li v-for="f in dashboardFiles" :key="f.id" class="mini-item">
                  <span class="mini-name">{{ f.name }}</span>
                  <span class="mini-meta">
                    {{ new Date(f.uploadedAt).toLocaleDateString() }}
                  </span>
                </li>
              </ul>

              <button
                class="btn-ghost small"
                type="button"
                @click="router.push('/files')"
              >
                Upload / Manage files
              </button>
            </template>
          </div>
        </section>
        <!-- My Files -->
        <FileOverview />
      </div>

      <!-- RIGHT column -->
      <div class="right-col">
        <!-- Calendar + session list -->
        <section class="card dash-card calendar-card">
          <div class="calendar-top">
            <div class="calendar-header">
              <button
                class="cal-nav"
                type="button"
                @click="prevMonth"
                aria-label="Previous month"
              >
                ‹
              </button>

              <div class="calendar-month">
                <div class="calendar-month__name">{{ monthLabel }}</div>
                <div class="calendar-month__year">{{ yearLabel }}</div>
              </div>

              <button
                class="cal-nav"
                type="button"
                @click="nextMonth"
                aria-label="Next month"
              >
                ›
              </button>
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
                hasSession: sessions.some((s) => s.dateKey === cell.key),
              }"
              @click="selectDay(cell.date)"
              :aria-label="cell.key"
            >
              <span class="dayNum">{{ cell.date.getDate() }}</span>
              <span
                v-if="sessions.some((s) => s.dateKey === cell.key)"
                class="dot"
              />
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
              <article
                v-for="s in selectedDaySessions"
                :key="s.id"
                class="sessionItem"
              >
                <div class="sessionItem__main">
                  <div class="sessionItem__name">{{ s.title }}</div>
                  <div class="sessionItem__meta">
                    Focus {{ s.focusMinutes }}m · Break {{ s.breakMinutes }}m ·
                    Cycles {{ s.cycles }}
                  </div>
                </div>

                <button
                  class="deleteBtn"
                  type="button"
                  @click="deleteSession(s.id)"
                >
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
                <input
                  class="field__input"
                  v-model="formTitle"
                  placeholder="e.g. COMP2230 Revision"
                />
              </label>

              <div class="fieldRow">
                <label class="field">
                  <span class="field__label">Focus (minutes)</span>
                  <input
                    class="field__input"
                    type="number"
                    v-model="formFocus"
                    min="5"
                    max="180"
                  />
                </label>

                <label class="field">
                  <span class="field__label">Break (minutes)</span>
                  <input
                    class="field__input"
                    type="number"
                    v-model="formBreak"
                    min="0"
                    max="60"
                  />
                </label>

                <label class="field">
                  <span class="field__label">Cycles</span>
                  <input
                    class="field__input"
                    type="number"
                    v-model="formCycles"
                    min="1"
                    max="12"
                  />
                </label>
              </div>

              <div class="modal__actions">
                <button class="btn-ghost" type="button" @click="cancelAdd">
                  Cancel
                </button>
                <button class="btn-primary" type="button" @click="addSession">
                  Save
                </button>
              </div>
            </div>
          </div>
        </section>

        <!-- My Subjects (now shows subject names, links to dedicated pages) -->
        <section class="card dash-card">
          <div class="card-head">
            <h2 class="card-title">Subjects</h2>
            <button
              class="link-pill"
              type="button"
              @click="router.push('/subjects')"
            >
              View all
            </button>
          </div>

          <div v-if="dashboardSubjects.length === 0" class="empty">
            No subjects yet. Add your first subject in
            <strong>Subjects</strong>.
            <div style="margin-top: 10px">
              <button
                class="btn-ghost small"
                type="button"
                @click="router.push('/subjects')"
              >
                Go to Subjects
              </button>
            </div>
          </div>

          <div v-else class="subjects-grid">
            <div
              v-for="s in dashboardSubjects"
              :key="s.id"
              class="subject-card"
            >
              <h3>{{ s.name }}</h3>
              <div class="subject-actions">
                <button
                  class="btn-ghost"
                  type="button"
                  @click="router.push(`/subjects/${s.id}`)"
                >
                  Course Dates
                </button>
                <button
                  class="btn-ghost"
                  type="button"
                  @click="router.push(`/subjects/${s.id}`)"
                >
                  Course Content
                </button>
              </div>
            </div>

            <button
              class="btn-ghost small"
              type="button"
              @click="router.push('/subjects')"
            >
              + Add / Manage subjects
            </button>
          </div>
        </section>
      </div>
    </div>
  </main>
</template>

<style scoped>
/* ---------- PAGE BACKGROUND ---------- */

/* Title  */
.title {
  margin: 0 0 22px;
  font-size: 40px;
  font-weight: 900;
  letter-spacing: -0.02em;
  color: #fff;
}

/* ---------- LAYOUT ---------- */
.dash-layout {
  display: grid;
  gap: 22px;
  max-width: 1100px;
  margin: 0 auto;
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

/* ---------- CARDS  ---------- */
.dash-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 18px;
}

/* Headings in cards */
.card-title {
  margin: 0 0 8px;
  color: #fff;
  font-weight: 900;
  letter-spacing: -0.01em;
}

.card-subtitle {
  margin: 0 0 12px;
  color: rgba(255, 255, 255, 0.9);
}

.muted {
  color: rgba(255, 255, 255, 0.9);
}

.list {
  margin: 0;
  padding-left: 18px;
  color: rgba(255, 255, 255, 0.9);
}

/* ---------- BUTTONS  ---------- */
.btn-primary {
  padding: 12px 20px;
  border-radius: 999px;
  font-weight: 800;
  border: none;
  cursor: pointer;
  transition: 0.2s ease;
  background: #fff;
  color: #0b3a8a;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.9);
}

/* “ghost” like Home secondary */
.btn-ghost {
  padding: 12px 20px;
  border-radius: 999px;
  font-weight: 800;
  cursor: pointer;
  transition: 0.2s ease;
  background: rgba(255, 255, 255, 0.12);
  border: 2px solid rgba(255, 255, 255, 0.55);
  color: #fff;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* smaller pill */
.btn-ghost.small {
  padding: 10px 14px;
}

/* ---------- “view all” pill ---------- */
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 10px;
}

.link-pill {
  padding: 10px 14px;
  border-radius: 999px;
  font-weight: 800;
  cursor: pointer;
  transition: 0.2s ease;
  background: rgba(255, 255, 255, 0.12);
  border: 2px solid rgba(255, 255, 255, 0.45);
  color: #fff;
  white-space: nowrap;
}

.link-pill:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* ---------- MY FILES BOX ---------- */
.files-card {
  padding-bottom: 22px;
}

.files-box {
  margin-top: 10px;
  border-radius: 16px;
  padding: 22px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
  min-height: 160px;
  display: grid;
  place-items: center;
  gap: 12px;
}

.files-text {
  margin: 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.4;
}

/* mini list */
.mini-list {
  width: 100%;
  margin: 0 0 6px;
  padding: 0;
  list-style: none;
  display: grid;
  gap: 10px;
}

.mini-item {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
}

.mini-name {
  font-weight: 900;
  color: #fff;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-meta {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 800;
  white-space: nowrap;
}

/* ---------- CALENDAR ---------- */
.calendar-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.addBtn {
  white-space: nowrap;
  padding: 10px 14px;
}

.calendar-header {
  display: grid;
  grid-template-columns: 40px 1fr 40px;
  align-items: center;
  gap: 10px;
}

.cal-nav {
  height: 38px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  transition: 0.2s ease;
}

.cal-nav:hover {
  background: rgba(255, 255, 255, 0.15);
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
  color: rgba(255, 255, 255, 0.85);
}

/* weekdays row */
.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin: 10px 0 8px;
}

.weekday {
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
  font-weight: 800;
}

/* grid */
.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.day {
  height: 46px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  cursor: pointer;
  font-weight: 900;
  position: relative;
  display: grid;
  place-items: center;
  transition: 0.2s ease;
}

.day:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* selected = like primary button */
.day.active {
  background: #fff;
  color: #0b3a8a;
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
  background: rgba(11, 58, 138, 0.85);
}

.calendar-selected {
  margin: 12px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
}

/* ---------- SESSION LIST ---------- */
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
  color: rgba(255, 255, 255, 0.9);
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
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
}

.sessionItem__name {
  font-weight: 900;
}

.sessionItem__meta {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
  color: rgba(255, 255, 255, 0.86);
}
.deleteBtn {
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.2);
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

.deleteBtn {
  padding: 10px 14px;
  border-radius: 999px;
  font-weight: 800;
  cursor: pointer;
  transition: 0.2s ease;
  background: rgba(255, 255, 255, 0.12);
  border: 2px solid rgba(255, 255, 255, 0.45);
  color: #fff;
  height: fit-content;
}

.deleteBtn:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* ---------- MODAL ---------- */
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
  backdrop-filter: blur(12px);
}

.modal__title {
  margin: 0 0 14px;
  color: #fff;
  font-weight: 900;
}

.field {
  display: grid;
  gap: 6px;
  margin-bottom: 12px;
}

.field__label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 900;
}

.field__input {
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  padding: 12px 14px;
  outline: none;
}

.field__input::placeholder {
  color: rgba(255, 255, 255, 0.65);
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

/* ---------- SUBJECTS ---------- */
.subjects-grid {
  display: grid;
  gap: 12px;
}

.subject-card {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 16px;
  padding: 14px;
}

.subject-card h3 {
  margin: 0 0 10px;
  color: #fff;
  font-weight: 900;
}

.subject-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
</style>
