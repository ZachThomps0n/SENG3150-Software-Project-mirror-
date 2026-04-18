<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "../store/store";

// This file handles the session edit page where users can update the details of a study session, add/remove/reorder activities, and start focus mode based on that session.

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

const props = defineProps<{
  sessionActivities?: SessionActivity[];
  sessionId?: number;
}>();

const route = useRoute();
const router = useRouter();
const store = useStore();

// const userId = store.userID;
const userId = 1;
const sessionId = ref<number>();

const loading = ref(true);
const saving = ref(false);
const error = ref<string | null>(null);
const success = ref<string | null>(null);

const session = ref<StudySession | null>(null);
const activities = ref<SessionActivity[]>([]);

const title = ref("");
const status = ref("ACTIVE");

const newActivityName = ref("");
const newActivityMinutes = ref<number | null>(10);
const newActivityNote = ref("");

const sortedActivities = computed(() =>
  [...activities.value].sort((a, b) => a.activityOrder - b.activityOrder),
);

const totalMinutes = computed(() =>
  activities.value.reduce((sum, activity) => sum + activity.durationMinutes, 0),
);

async function loadSession() {
  try {
    loading.value = true;
    error.value = null;
    success.value = null;

    const sessionRes = await fetch(
      `http://localhost:8080/api/study-sessions/${sessionId.value}?userId=${userId}`,
    );

    if (!sessionRes.ok) {
      throw new Error("Failed to load session.");
    }

    const sessionData: StudySession = await sessionRes.json();
    session.value = sessionData;

    title.value = sessionData.title;
    status.value = sessionData.status;

    const activitiesRes = await fetch(
      `http://localhost:8080/api/session-activities?sessionId=${sessionId.value}`,
    );

    if (!activitiesRes.ok) {
      throw new Error("Failed to load session activities.");
    }

    const activityData = await activitiesRes.json();
    if (activities.value.length == 0) {
      activities.value = activityData.map((item: SessionActivity) => ({
        ...item,
        note: item.note ?? null,
      }));
    }
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to load session.";
  } finally {
    loading.value = false;
  }
}

async function saveSession() {
  try {
    saving.value = true;
    error.value = null;
    success.value = null;

    const res = await fetch(
      `http://localhost:8080/api/study-sessions/${sessionId.value}`,
      {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          sessionId: sessionId.value,
          userId,
          title: title.value,
          status: status.value,
          totalMinutes: totalMinutes.value,
        }),
      },
    );

    if (!res.ok) {
      throw new Error("Failed to update session.");
    }

    success.value = "Session saved.";
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to update session.";
  } finally {
    saving.value = false;
  }
}

async function saveAsPlan() {
  try {
    error.value = null;
    success.value = null;

    const res = await fetch(
      `http://localhost:8080/api/study-sessions/${sessionId.value}/save-as-plan?userId=${userId}`,
      {
        method: "POST",
      },
    );

    if (!res.ok) {
      throw new Error("Failed to save as plan.");
    }

    success.value = "Plan saved successfully.";
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to save as plan.";
  }
}

async function addActivity() {
  if (
    !newActivityName.value.trim() ||
    !newActivityMinutes.value ||
    newActivityMinutes.value <= 0
  ) {
    return;
  }

  try {
    error.value = null;
    success.value = null;

    const nextOrder =
      activities.value.length > 0
        ? Math.max(...activities.value.map((a) => a.activityOrder)) + 1
        : 1;

    const res = await fetch("http://localhost:8080/api/session-activities", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        sessionId: sessionId.value,
        activityName: newActivityName.value.trim(),
        durationMinutes: newActivityMinutes.value,
        activityOrder: nextOrder,
        note: newActivityNote.value || null,
        isCompleted: false,
      }),
    });

    if (!res.ok) {
      throw new Error("Failed to add activity.");
    }

    const saved: SessionActivity = await res.json();
    activities.value.push({
      ...saved,
      note: saved.note ?? null,
    });

    await saveSessionSilently();

    newActivityName.value = "";
    newActivityMinutes.value = 10;
    newActivityNote.value = "";
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to add activity.";
  }
}

async function removeActivity(id: number) {
  try {
    error.value = null;
    success.value = null;

    const res = await fetch(
      `http://localhost:8080/api/session-activities/${id}`,
      {
        method: "DELETE",
      },
    );

    if (!res.ok) {
      throw new Error("Failed to remove activity.");
    }

    activities.value = activities.value.filter(
      (a) => a.sessionActivityId !== id,
    );
    await saveSessionSilently();
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to remove activity.";
  }
}

async function saveSessionSilently() {
  await fetch(`http://localhost:8080/api/study-sessions/${sessionId.value}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      sessionId: sessionId.value,
      userId,
      title: title.value,
      status: status.value,
      totalMinutes: totalMinutes.value,
    }),
  });
}

async function moveUp(index: number) {
  if (index <= 0) return;

  const reordered = [...sortedActivities.value];
  const current = reordered[index];
  const previous = reordered[index - 1];

  if (!current || !previous) return;

  reordered[index - 1] = current;
  reordered[index] = previous;

  activities.value = reordered.map(
    (item, idx): SessionActivity => ({
      ...item,
      note: item.note ?? null,
      activityOrder: idx + 1,
    }),
  );
}

async function moveDown(index: number) {
  if (index >= sortedActivities.value.length - 1) return;

  const reordered = [...sortedActivities.value];
  const current = reordered[index];
  const next = reordered[index + 1];

  if (!current || !next) return;

  reordered[index] = next;
  reordered[index + 1] = current;

  activities.value = reordered.map(
    (item, idx): SessionActivity => ({
      ...item,
      note: item.note ?? null,
      activityOrder: idx + 1,
    }),
  );
}

function startFocusMode() {
  router.push(`/focus/${sessionId.value}`);
}

onMounted(async () => {
  if (props.sessionActivities != undefined) {
    activities.value = props.sessionActivities;
  }

  console.log(props.sessionId);
  if (props.sessionId != undefined) {
    sessionId.value = props.sessionId;
  } else if (route.params.id != undefined) {
    sessionId.value = +route.params.id;
  }

  if (sessionId.value != undefined) {
    await loadSession();
  }
});
</script>

<template>
  <main class="page edit-session-page">
    <div class="edit-session-header">
      <h1 class="page-title">Edit Session</h1>
      <p class="page-subtitle">
        Update the session details, add activities, and reorder them before
        starting focus mode.
      </p>
    </div>

    <div v-if="loading" class="info">Loading session...</div>

    <div v-else-if="error" class="error">
      {{ error }}
    </div>

    <div v-else class="layout">
      <section class="panel">
        <h2>Session Details</h2>

        <div class="field">
          <label>Title</label>
          <input
            v-model="title"
            class="input"
            type="text"
            placeholder="Session title"
          />
        </div>

        <div class="field">
          <label>Status</label>
          <select v-model="status" class="input">
            <option value="ACTIVE">ACTIVE</option>
            <option value="COMPLETED">COMPLETED</option>
            <option value="DRAFT">DRAFT</option>
          </select>
        </div>

        <div class="field">
          <label>Total Minutes</label>
          <input class="input" type="number" :value="totalMinutes" readonly />
        </div>

        <div class="actions">
          <button class="btn-primary" type="button" @click="saveSession">
            Save Session
          </button>
          <button class="btn-secondary" type="button" @click="saveAsPlan">
            Save as Plan
          </button>
          <button class="btn-primary" type="button" @click="startFocusMode">
            Start Focus Mode
          </button>
        </div>

        <div v-if="saving" class="info">Saving changes...</div>
        <div v-if="success" class="success">{{ success }}</div>
      </section>

      <section class="edit-card">
        <h2 class="card-title">Add Activity</h2>

        <div class="field">
          <label>Activity name</label>
          <input
            v-model="newActivityName"
            class="input"
            type="text"
            placeholder="e.g. Flashcards"
          />
        </div>

        <div class="field">
          <label>Minutes</label>
          <input
            v-model.number="newActivityMinutes"
            class="input"
            type="number"
            min="1"
          />
        </div>

        <div class="field">
          <label>Note</label>
          <input
            v-model="newActivityNote"
            class="input"
            type="text"
            placeholder="Optional note"
          />
        </div>

        <button type="button" class="btn-primary" @click="addActivity">
          Add Activity
        </button>
      </section>

      <section class="panel">
        <h2>Activity Order</h2>
        <p class="panel-subtitle">Reorder and manage the session activities.</p>

        <ul class="activity-list">
          <li
            v-for="(block, index) in sortedActivities"
            :key="block.sessionActivityId"
            class="activity-item"
          >
            <div class="activity-main">
              <div class="activity-name">{{ block.activityName }}</div>
              <div class="activity-meta">{{ block.durationMinutes }} min</div>
              <div v-if="block.note" class="activity-note">
                {{ block.note }}
              </div>
            </div>

            <div class="activity-actions">
              <button type="button" class="small-btn" @click="moveUp(index)">
                ↑
              </button>
              <button type="button" class="small-btn" @click="moveDown(index)">
                ↓
              </button>
              <button
                type="button"
                class="small-btn danger"
                @click="removeActivity(block.sessionActivityId)"
              >
                Remove
              </button>
            </div>
          </li>
        </ul>
      </section>
    </div>
  </main>
</template>

<style scoped>
.edit-session-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.edit-session-header {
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

.layout {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr 1fr;
  gap: 20px;
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: 1fr;
  }
}

.panel {
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 14px;
  padding: 18px;
  color: #0f172a;
}

.panel h2 {
  margin-top: 0;
}

.panel-subtitle {
  color: #64748b;
  margin-bottom: 12px;
}

.info {
  margin-top: 12px;
  color: #2563eb;
  font-weight: 700;
}

.success {
  margin-top: 12px;
  color: #166534;
  font-weight: 700;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
}

.edit-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.card-title {
  margin: 0 0 16px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.field {
  margin-bottom: 14px;
}

label {
  display: block;
  font-weight: 800;
  margin-bottom: 8px;
}

.input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #ffffff;
  color: #0f172a;
  outline: none;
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
  padding: 12px;
  border-radius: 14px;
  background: #f8fafc;
  border: 1px solid rgba(15, 23, 42, 0.08);
}

.activity-name {
  font-weight: 900;
}

.activity-meta {
  font-size: 13px;
  color: #475569;
  margin-top: 4px;
}

.activity-note {
  font-size: 13px;
  color: #64748b;
  margin-top: 4px;
}

.activity-actions {
  display: flex;
  gap: 8px;
  align-items: flex-start;
}

.small-btn {
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #ffffff;
  border-radius: 10px;
  padding: 8px 10px;
  cursor: pointer;
  font-weight: 800;
}

.small-btn.danger {
  color: #b91c1c;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 16px;
}

.btn-primary,
.btn-secondary,
.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  text-decoration: none;
  cursor: pointer;
  border: none;
}

.btn-primary {
  background: #ffffff;
  color: #0b3a8a;
}

.btn-secondary {
  background: #dbeafe;
  color: #1d4ed8;
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}
</style>
