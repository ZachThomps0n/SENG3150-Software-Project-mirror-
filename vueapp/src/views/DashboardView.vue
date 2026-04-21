<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";

import { useStore } from "../store/store";
import { useFilesStore } from "../store/filesStore";
import { useSubjectsStore } from "../store/subjectsStore";

import AIFloatingChat from "../components/AIFloatingChat.vue";
import CourseFileView from "./CourseFileView.vue";
import FileOverview from "./FileOverview.vue";
import type { Course } from "../types/General.types";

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

// shows only a few items on dashboard
const dashboardFiles = computed(() => filesStore.recentFiles.slice(0, 3));
const dashboardCourses = computed(() => {
  return store.dashConfig.courseList;
});

const loading = ref(true);
const error = ref<string | null>(null);

const sessions = ref<StudySession[]>([]);
const plans = ref<StudyPlan[]>([]);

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

const userId = computed(() => store.userId);

/* ---------- Data loading ---------- */
async function loadDashboardData() {
  try {
    loading.value = true;
    error.value = null;

    const [sessionsRes, plansRes] = await Promise.all([
      fetch(`http://localhost:8080/api/study-sessions?userId=${userId.value}`),
      fetch(`http://localhost:8080/api/plans?userId=${userId.value}`),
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
    error.value =
      err instanceof Error ? err.message : "Failed to load dashboard.";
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
  sessions.value.filter(
    (session) => sessionDateKey(session) === selectedKey.value,
  ),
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

const selectedCourse = ref<Course | null>();
const showCourseContent = ref<boolean>(false);

function openCourseContent(course: Course) {
  selectedCourse.value = course;
  showCourseContent.value = true;
}

function backToDashboard() {
  selectedCourse.value = null;
  showCourseContent.value = false;
}

function goToFiles() {
  router.push("/files");
}

function goToUploadFile() {
  router.push("/files");
}
</script>

<template>
  <main v-if="!showCourseContent" class="page dashboard-page">
    <h1 class="title">Dashboard</h1>
    <!-- Notification toast  -->
    <!-- <div
      v-if="notice"
      style="
        margin: 14px 0 20px;
        padding: 14px 18px;
        border-radius: 14px;
        font-weight: 800;
        max-width: 520px;
        background: #22c55e;
        color: white;
        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.25);
      "
    >
      {{ notice.message }}
    </div> -->
    <div class="dash-layout">
      <!-- LEFT column -->
      <div class="left-col">
        <section class="card dash-card">
          <div class="session-hero">
            <div class="session-hero__content">
              <h2 class="card-title">Start a New Session</h2>
              <p class="card-subtitle">
                Create a study session and launch Focus Mode when ready.
              </p>
            </div>

            <button
              class="btn-primary hero-btn"
              type="button"
              @click="goToNewSession"
            >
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

          <div v-if="plans.length === 0" class="empty">No saved plans yet.</div>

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
          <p class="muted">
            <strong>Sessions:</strong> {{ selectedDayStats.count }}
          </p>
          <p class="muted">
            <strong>Total planned time:</strong>
            {{ selectedDayStats.totalMinutes }} min
          </p>
          <p class="muted">
            <strong>Completed sessions:</strong>
            {{ selectedDayStats.completedCount }}
          </p>
        </section>

        <section class="card dash-card">
          <div class="card-head">
            <h2 class="card-title">My Files</h2>
            <div class="files-actions">
              <button class="btn-ghost small" type="button" @click="goToFiles">
                Go to Files
              </button>
              <button
                class="btn-primary small-primary"
                type="button"
                @click="goToUploadFile"
              >
                Upload File
              </button>
            </div>
          </div>

          <div class="files-overview-wrap">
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

            <button
              class="btn-primary addBtn"
              type="button"
              @click="goToNewSession"
            >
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

        <!-- My Courses (now shows subject names, links to dedicated pages) -->
        <section class="card dash-card">
          <div class="card-head">
            <h2 class="card-title">Courses</h2>
            <button
              class="link-pill"
              type="button"
              @click="router.push('/files')"
            >
              View all
            </button>
          </div>

          <div v-if="dashboardCourses.length === 0" class="empty">
            No courses yet. Make sure you enrolled into course through Canvas
          </div>

          <div v-else class="subjects-grid">
            <div
              v-for="s in dashboardCourses"
              :key="s.course_id"
              class="subject-card"
            >
              <div class="subject-actions">
                <h5 class="pt-2" style="color: white">{{ s.course_code }}</h5>
                <button
                  class="btn-ghost"
                  type="button"
                  @click="openCourseContent(s)"
                >
                  Course Content
                </button>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>

    <AIFloatingChat />
  </main>
  <div v-if="showCourseContent && selectedCourse != null">
    <CourseFileView
      :course="selectedCourse"
      :update-table-trigger="true"
      @back="backToDashboard()"
    />
  </div>
</template>

<style scoped>
/* ---------- PAGE BACKGROUND ---------- */

/* notification toast */
.toast {
  margin: 14px 0 20px;
  padding: 14px 18px;
  border-radius: 14px;
  font-weight: 800;
  max-width: 520px;
  width: fit-content;

  background: #22c55e;
  color: white;

  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.25);
}
/* Title  */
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
  -webkit-backdrop-filter: blur(10px);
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

.session-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 18px;
}

.session-hero__content {
  flex: 1;
  min-width: 0;
}

.hero-btn {
  margin-left: auto;
  flex: 0 0 auto;
  min-width: 170px;
  white-space: nowrap;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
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
  flex: 0 0 auto;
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

.files-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.files-overview-wrap {
  margin-top: 8px;
}

/* Makes the inside FileOverview use this card only, not another nested card look */
.files-overview-wrap :deep(.files-card),
.files-overview-wrap :deep(.card),
.files-overview-wrap :deep(.files-shell) {
  background: transparent;
  border: none;
  box-shadow: none;
  padding: 0;
}

@media (max-width: 900px) {
  .session-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-btn {
    margin-left: 0;
    width: 100%;
  }

  .calendar-top {
    flex-direction: column;
    align-items: stretch;
  }

  .addBtn {
    width: 100%;
  }

  .card-head {
    flex-wrap: wrap;
  }
}
</style>
