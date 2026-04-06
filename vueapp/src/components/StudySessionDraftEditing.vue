<script setup lang="ts">
import { computed, ref, watch } from "vue";
import StudySessionForm from "../components/StudySessionForm.vue";
import axios from "axios";
import { useStore } from "../store/store";
import { useRouter } from "vue-router";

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
  activityBlocks: SessionActivity[];
  courseId: number;
}>();

const filteredActivities = ref<SessionActivity[]>([...props.activityBlocks]);

const store = useStore();
const router = useRouter();

const loading = ref(true);
const saving = ref(false);
const error = ref<string | null>(null);
const success = ref<string | null>(null);
const sessionId = ref<number>(-1);

const newActivityName = ref("");
const newActivityMinutes = ref<number | null>(10);

const server = store.server;

const userId = computed(() => {
  return store.userID;
});

const title = ref<string>("");
const status = ref<string>("ACTIVE");
const newActivityNote = ref("");

//Ensures list is updated from prop
//In this case very unlucky since we control the user getting AI
//Study session response
watch(
  () => props.activityBlocks,
  (newBlocks) => {
    filteredActivities.value = [...newBlocks];
  },
  { immediate: true },
);

const sessionTotalDuration = computed(() => {
  var duration = 0;

  props.activityBlocks.forEach((a: SessionActivity) => {
    duration += a.durationMinutes;
  });

  return duration;
});

const initialData = computed(() => {
  return {
    userId: userId.value,
    sessionName: "",
    courseId: props.courseId,
    durationMinutes: sessionTotalDuration.value,
  };
});

async function handleUpdate(payload: {
  userId: number;
  sessionName: string;
  courseId: number;
  notes?: string;
  sessionDate: string;
  startTime?: string | null;
  endTime?: string | null;
  durationMinutes?: number | null;
  breakMinutes?: number | null;
}) {
  try {
    const parameters = {
      userId: payload.userId,
      planId: 1,
      courseId: props.courseId,
      title: payload.sessionName,
      status: "ACTIVE",
      notes: payload.notes,
      startedAt: payload.startTime,
      totalMinutes: sessionTotalDuration.value + (payload.breakMinutes ?? 0),
    };

    const response = await axios.post(
      server + "/study-sessions/createSession",
      parameters,
    );

    sessionId.value = response.data.sessionId;

    saveSessionActivities(filteredActivities.value);
  } catch (e) {
    console.error(e);
  }
}

async function saveSession() {
  try {
    saving.value = true;
    error.value = null;
    success.value = null;

    var userID = userId.value;

    const res = await fetch(
      `http://localhost:8080/api/study-sessions/${sessionId}`,
      {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          sessionId,
          userID,
          title: title.value,
          status: status.value,
          totalMinutes: sessionTotalDuration.value,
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
    await saveSession();
    success.value = "Session saved as a reusable plan setup.";
  } catch {
    error.value = "Failed to save as plan.";
  }
}

async function saveSessionActivities(activities: SessionActivity[]) {
  try {
    await Promise.all(
      activities.map((activity: SessionActivity, index: number) => {
        const parameters = {
          sessionId: sessionId.value,
          activityName: activity.activityName,
          durationMinutes: activity.durationMinutes,
          activityOrder: index,
          note: "",
        };

        const resposne = axios.post(
          server + "/session-activities/createActivity",
          parameters,
        );
      }),
    );
  } catch (e) {
    console.error(e);
  }
}

function startFocusMode() {
  router.push(`/focus/${sessionId}`);
}

function moveUp(index: number) {
  if (index <= 0) return;
  const blocks = [...filteredActivities.value];

  const current = blocks[index];
  const previous = blocks[index - 1];

  if (!current || !previous) return;

  filteredActivities.value[index - 1] = current;
  filteredActivities.value[index] = previous;
}

function moveDown(index: number) {
  if (index >= filteredActivities.value.length - 1) return;
  const blocks = [...filteredActivities.value];

  const current = blocks[index];
  const next = blocks[(index = 1)];

  if (!current || !next) return;

  filteredActivities.value[index + 1] = current;
  filteredActivities.value[index] = next;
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
      filteredActivities.value.length > 0
        ? Math.max(...filteredActivities.value.map((a) => a.activityOrder)) + 1
        : 1;

    const res = await fetch("http://localhost:8080/api/session-activities", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        sessionId,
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
    filteredActivities.value.push({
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

async function saveSessionSilently() {
  await fetch(`http://localhost:8080/api/study-sessions/${sessionId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      sessionId,
      userId,
      title: title.value,
      status: status.value,
      totalMinutes: sessionTotalDuration.value,
    }),
  });
}

function removeActivity(id: number) {
  filteredActivities.value = props.activityBlocks.filter(
    (block) => block.sessionActivityId !== id,
  );
}
</script>
<!-- <template>
  <main class="page edit-session-page">
    <div class="edit-session-header">
      <h1 class="page-title">Edit Session</h1>
      <p class="page-subtitle">
        You can reorder and edit blocks before starting focus mode.
      </p>
    </div>

    <div v-if="activityBlocks" class="layout">
      <section class="panel">
        <h2>Session Details</h2>

        <StudySessionForm
          :user-id="userId"
          :initial-data="initialData"
          @submit="handleUpdate"
        />

        <div v-if="saving" class="info">Saving changes...</div>
      </section>

      <section class="panel">
        <h2>Activity Order</h2>
        <p class="panel-subtitle">
          You can reorder activities here. This is UI-only for now.
        </p>

        <ul class="activity-list">
          <li
            v-for="(block, index) in filteredActivities"
            :key="block.id"
            class="activity-item"
          >
            <div class="activity-main">
              <div class="activity-name">{{ block.name }}</div>
              <div class="activity-meta">{{ block.minutes }} min</div>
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
                @click="removeActivity(block.id)"
              >
                Remove
              </button>
            </div>
          </li>
        </ul>

        <div class="actions">
          <button class="btn-ghost" type="button">Save Plan</button>
          <RouterLink class="btn-primary" to="/focus"
            >Start Focus Mode</RouterLink
          >
        </div>
      </section>

      <section class="edit-card">
        <h2 class="card-title">Add Block</h2>

        <div class="field">
          <label>Block name</label>
          <input
            class="input"
            type="text"
            placeholder="e.g. Flashcards"
            v-model="newActivityName"
          />
          <label>Minutes</label>
          <input
            class="input"
            type="number"
            placeholder="e.g. 5"
            v-model="newActivityMinutes"
          />
        </div>

        <button type="button" class="btn-primary" @click="addActivity">
          Add Activity
        </button>
      </section>
    </div>
  </main>
</template> -->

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
          <input
            class="input"
            type="number"
            :value="sessionTotalDuration"
            readonly
          />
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
            v-for="(block, index) in filteredActivities"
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
  grid-template-columns: 1.5fr 1fr;
  gap: 20px;
}

@media (max-width: 900px) {
  .layout {
    grid-template-columns: 1fr;
  }
}

.panel {
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 14px;
  padding: 18px;
  color: black;
}

.panel h2 {
  margin-top: 0;
}

.panel-subtitle {
  color: #666;
  margin-bottom: 12px;
}

.info {
  margin-top: 12px;
  color: #2563eb;
}

@media (min-width: 960px) {
  .layout {
    grid-template-columns: 1.5fr 1fr;
  }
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

.blocks {
  list-style: none;
  padding: 0;
  margin: 0;
}

.block {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  margin-bottom: 10px;
}

.block-title {
  font-weight: 900;
  color: #ffffff;
}

.block-meta {
  color: rgba(255, 255, 255, 0.82);
  font-weight: 700;
}

.field {
  margin-bottom: 14px;
}

label {
  display: block;
  font-weight: 800;
  margin-bottom: 8px;
  color: #ffffff;
}

.input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(0, 0, 0, 0.12);
  color: #ffffff;
  outline: none;
}

.input::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.input:focus {
  border-color: rgba(255, 255, 255, 0.35);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.06);
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 16px;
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
  border: none;
  cursor: pointer;
  transition:
    background 0.15s ease,
    transform 0.15s ease;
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
  cursor: pointer;
  transition:
    background 0.15s ease,
    transform 0.15s ease;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}
</style>
