<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";

import { useStore } from "../store/store";
import { useFilesStore } from "../store/filesStore";
import { useSubjectsStore } from "../store/subjectsStore";

import AIFloatingChat from "../components/AIFloatingChat.vue";
import FileOverview from "./FileOverview.vue";

/**
 * Dashboard page
 * Loads sessions and plans from the backend and shows a calendar-based overview of study activity.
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

type StudyPlan = {
  planId: number;
  userId: number;
  title: string;
  goal?: string | null;
  note?: string | null;
  totalMinutes: number;
  createdAt?: string | null;
};

type Cell = {
  date: Date;
  inMonth: boolean;
  isToday: boolean;
  isSelected: boolean;
  key: string;
};

const router = useRouter();
const store = useStore();
const filesStore = useFilesStore();
const subjectsStore = useSubjectsStore();

const userId = store.userID;

const loading = ref(true);
const error = ref<string | null>(null);

const sessions = ref<StudySession[]>([]);
const plans = ref<StudyPlan[]>([]);

const dashboardFiles = computed(() => filesStore.recentFiles.slice(0, 3));
const dashboardSubjects = computed(() => subjectsStore.subjects.slice(0, 2));

/* ---------- Calendar state ---------- */
const weekDays = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];

const currentMonth = ref(new Date());
currentMonth.value = new Date(
  currentMonth.value.getFullYear(),
  currentMonth.value.getMonth(),
  1,
);

const selectedDate = ref(new Date());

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
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
}

/**
 * Converts a session timestamp into the same key format used by the calendar.
 * Uses startedAt first, then completedAt as a fallback.
 */
function sessionDateKey(session: StudySession) {
  const raw = session.startedAt ?? session.completedAt;
  if (!raw) return null;

  const d = new Date(raw);
  if (Number.isNaN(d.getTime())) return null;

  return dateKey(d);
}

const monthYearLabel = computed(() =>
  new Intl.DateTimeFormat(undefined, {
    month: "long",
    year: "numeric",
  }).format(currentMonth.value),
);

const calendarCells = computed<Cell[]>(() => {
  const firstOfMonth = new Date(
    currentMonth.value.getFullYear(),
    currentMonth.value.getMonth(),
    1,
  );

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

/* ---------- Data loading ---------- */
async function loadDashboardData() {
  try {
    loading.value = true;
    error.value = null;

    const [sessionsRes, plansRes] = await Promise.all([
      fetch(`http://localhost:8080/api/study-sessions?userId=${userId}`),
      fetch(`http://localhost:8080/api/plans?userId=${userId}`),
    ]);

    if (!sessionsRes.ok) {
      throw new Error("Failed to load sessions.");
    }

    if (!plansRes.ok) {
      throw new Error("Failed to load plans.");
    }

    sessions.value = await sessionsRes.json();
    plans.value = await plansRes.json();
  } catch (err) {
    console.error("Failed to load dashboard data:", err);
    error.value = err instanceof Error ? err.message : "Failed to load dashboard.";
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadDashboardData();
});

/* ---------- Selected day ---------- */
const selectedKey = computed(() => dateKey(selectedDate.value));

const selectedDaySessions = computed(() =>
  sessions.value.filter((session) => sessionDateKey(session) === selectedKey.value),
);

const selectedDayStats = computed(() => {
  const list = selectedDaySessions.value;
  const count = list.length;

  const totalMinutes = list.reduce(
    (sum, session) => sum + (session.totalMinutes ?? 0),
    0,
  );

  const completedCount = list.filter(
    (session) => session.status === "COMPLETED",
  ).length;

  return {
    count,
    totalMinutes,
    completedCount,
  };
});

const selectedLabel = computed(() =>
  new Intl.DateTimeFormat(undefined, {
    weekday: "long",
    day: "2-digit",
    month: "long",
    year: "numeric",
  }).format(selectedDate.value),
);

/* ---------- Helpers ---------- */
function hasSessionOnDay(key: string) {
  return sessions.value.some((session) => sessionDateKey(session) === key);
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

function goToNewSession() {
  router.push("/sessions/new");
}

function openPlan(planId: number) {
  router.push(`/plans/${planId}`);
}
</script>

<template>
  <main class="page dashboard-page">
    <h1 class="title">Dashboard</h1>

    <div v-if="loading" class="info-box">
      Loading dashboard...
    </div>

    <div v-else-if="error" class="error-box">
      {{ error }}
    </div>

    <div v-else class="dash-layout">
      <div class="left-col">
        <section class="card dash-card">
          <div class="card-head">
            <div>
              <h2 class="card-title">Start a New Session</h2>
              <p class="card-subtitle">
                Create a study session and launch Focus Mode when ready.
              </p>
            </div>

            <button class="btn-primary hero-btn" type="button" @click="goToNewSession">
              New Session
            </button>
          </div>
        </section>

        <section class="card dash-card">
          <div class="card-head">
            <h2 class="card-title">Saved Plans</h2>
            <button
              class="link-pill"
              type="button"
              @click="router.push('/plans')"
            >
              View all
            </button>
          </div>

          <div v-if="plans.length === 0" class="empty">
            No saved plans yet.
          </div>

          <div v-else class="simple-list">
            <article
              v-for="plan in plans.slice(0, 3)"
              :key="plan.planId"
              class="simple-item"
            >
              <div class="simple-main">
                <div class="simple-name">{{ plan.title }}</div>
                <div class="simple-meta">{{ plan.totalMinutes }} min</div>
              </div>

              <button
                class="small-btn"
                type="button"
                @click="openPlan(plan.planId)"
              >
                Open
              </button>
            </article>
          </div>
        </section>

        <section class="card dash-card">
          <h2 class="card-title">Selected Day</h2>
          <p class="muted"><strong>Date:</strong> {{ selectedLabel }}</p>
          <p class="muted"><strong>Sessions:</strong> {{ selectedDayStats.count }}</p>
          <p class="muted">
            <strong>Total planned time:</strong> {{ selectedDayStats.totalMinutes }} min
          </p>
          <p class="muted">
            <strong>Completed sessions:</strong> {{ selectedDayStats.completedCount }}
          </p>
        </section>

        <section class="card dash-card files-card">
          <div class="card-head">
            <h2 class="card-title">My Files</h2>
            <div class="files-actions">
              <button
                class="btn-ghost small"
                type="button"
                @click="router.push('/files')"
              >
                Go to Files
              </button>
              <button
                class="btn-primary small-primary"
                type="button"
                @click="router.push('/files')"
              >
                Upload File
              </button>
            </div>
          </div>

          <div class="files-shell">
            <FileOverview />
          </div>
        </section>
      </div>

      <div class="right-col">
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
                {{ monthYearLabel }}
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

            <button class="btn-primary addBtn" type="button" @click="goToNewSession">
              + New Session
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
                hasSession: hasSessionOnDay(cell.key),
              }"
              @click="selectDay(cell.date)"
              :aria-label="cell.key"
            >
              <span class="dayNum">{{ cell.date.getDate() }}</span>
              <span v-if="hasSessionOnDay(cell.key)" class="dot" />
            </button>
          </div>

          <p class="calendar-selected">Selected: {{ selectedLabel }}</p>

          <div class="sessionList">
            <div class="sessionList__title">Sessions for This Day</div>

            <div v-if="selectedDaySessions.length === 0" class="empty">
              No sessions for this day.
            </div>

            <div v-else class="sessionItems">
              <article
                v-for="session in selectedDaySessions"
                :key="session.sessionId"
                class="sessionItem"
              >
                <div class="sessionItem__main">
                  <div class="sessionItem__name">{{ session.title }}</div>
                  <div class="sessionItem__meta">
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
            No subjects yet. Add your first subject in <strong>Subjects</strong>.
            <div class="top-space">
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
                  Open Subject
                </button>
              </div>
            </div>

            <button
              class="btn-ghost small"
              type="button"
              @click="router.push('/subjects')"
            >
              Manage Subjects
            </button>
          </div>
        </section>
      </div>
    </div>

    <AIFloatingChat />
  </main>
</template>

<style scoped>
.title {
  margin: 0 0 22px;
  font-size: 40px;
  font-weight: 900;
  letter-spacing: -0.02em;
  color: #fff;
}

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

.dash-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 18px;
  color: #fff;
}

.card-title {
  margin: 0 0 8px;
  color: #fff;
  font-weight: 900;
  letter-spacing: -0.01em;
}

.card-subtitle,
.muted {
  color: rgba(255, 255, 255, 0.9);
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.hero-btn {
  white-space: nowrap;
  min-width: 170px;
}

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

.small-primary {
  padding: 10px 16px;
}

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

.btn-ghost.small {
  padding: 10px 14px;
}

.link-pill,
.small-btn {
  padding: 10px 14px;
  border-radius: 999px;
  font-weight: 800;
  cursor: pointer;
  transition: 0.2s ease;
  background: rgba(255, 255, 255, 0.12);
  border: 2px solid rgba(255, 255, 255, 0.45);
  color: #fff;
}

.link-pill:hover,
.small-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

.simple-list,
.sessionItems,
.subjects-grid {
  display: grid;
  gap: 12px;
}

.simple-item,
.sessionItem,
.subject-card {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  padding: 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
}

.simple-main,
.sessionItem__main {
  min-width: 0;
}

.simple-name,
.sessionItem__name,
.subject-card h3 {
  font-weight: 900;
  color: #fff;
  margin: 0;
}

.simple-meta,
.sessionItem__meta {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.86);
}

.empty {
  color: rgba(255, 255, 255, 0.9);
  padding: 10px 0;
}

.info-box,
.error-box {
  max-width: 1100px;
  margin: 0 auto 18px;
  padding: 14px 16px;
  border-radius: 14px;
  font-weight: 800;
}

.info-box {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.error-box {
  background: rgba(127, 29, 29, 0.4);
  color: #fecaca;
  border: 1px solid rgba(254, 202, 202, 0.35);
}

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
  grid-template-columns: 40px auto 40px;
  align-items: center;
  gap: 10px;
}

.calendar-month {
  text-align: center;
  font-weight: 900;
  color: #fff;
  white-space: nowrap;
  line-height: 1;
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

.sessionList {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid rgba(255, 255, 255, 0.18);
}

.sessionList__title {
  font-weight: 900;
  margin-bottom: 10px;
}

.top-space {
  margin-top: 10px;
}

.subject-actions {
  display: flex;
  gap: 10px;
}

.files-card {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.files-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.files-shell {
  padding: 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
}

@media (max-width: 700px) {
  .calendar-top {
    flex-direction: column;
    align-items: stretch;
  }

  .card-head {
    align-items: stretch;
  }

  .hero-btn,
  .addBtn {
    width: 100%;
  }

  .files-actions {
    width: 100%;
  }
}
</style>