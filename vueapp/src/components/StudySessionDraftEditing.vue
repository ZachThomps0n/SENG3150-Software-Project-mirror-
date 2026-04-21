<script setup lang="ts">
import { computed, ref, watch } from "vue";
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

async function saveSession() {
  try {
    saving.value = true;
    error.value = null;
    success.value = null;

    const parameters = {
      sessionId: sessionId,
      userId: userId.value,
      title: title.value,
      status: status.value,
      totalMinutes: sessionTotalDuration.value,
    };

    const res = await axios.put(
      `http://localhost:8080/api/study-sessions/${sessionId}`,
      parameters,
    );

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

    const parameters = {
      sessionId: sessionId,
      activityName: newActivityName.value.trim(),
      durationMinutes: newActivityMinutes.value,
      activityOrder: nextOrder,
      note: newActivityNote.value || null,
      isCompleted: false,
    };

    const res = await axios.post(
      "http://localhost:8080/api/session-activities",
      parameters,
    );

    const saved: SessionActivity = await res.data;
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
  const parameters = {
    sessionId: sessionId,
    userId: userId.value,
    title: title.value,
    status: status.value,
    totalMinutes: sessionTotalDuration.value,
  };

  axios.put(
    `http://localhost:8080/api/study-sessions/${sessionId}`,
    parameters,
  );
}

function removeActivity(id: number) {
  filteredActivities.value = props.activityBlocks.filter(
    (block) => block.sessionActivityId !== id,
  );
}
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
  max-width: 46rem;
}

.layout {
  display: grid;
  grid-template-columns: 1.2fr 0.9fr 1.1fr;
  gap: 20px;
  align-items: start;
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: 1fr;
  }
}

.panel,
.edit-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
  color: #ffffff;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.16);
}

.panel h2,
.card-title {
  margin: 0 0 14px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
  letter-spacing: -0.01em;
}

.panel-subtitle {
  margin: 0 0 16px;
  color: rgba(255, 255, 255, 0.78);
  line-height: 1.5;
}

.info {
  margin-top: 12px;
  color: #ffffff;
  font-weight: 700;
}

.success {
  margin-top: 12px;
  color: #bbf7d0;
  font-weight: 700;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
}

.field {
  margin-bottom: 16px;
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
  appearance: none;
}

.input::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.input:focus {
  border-color: rgba(255, 255, 255, 0.35);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.06);
}

select.input option {
  color: #0f172a;
  background: #ffffff;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
}

.btn-primary,
.btn-secondary,
.btn-ghost,
.small-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  font-weight: 900;
  cursor: pointer;
  transition:
    background 0.15s ease,
    transform 0.15s ease,
    border-color 0.15s ease;
}

.btn-primary,
.btn-secondary,
.btn-ghost {
  padding: 12px 18px;
  border: none;
}

.btn-primary {
  background: #ffffff;
  color: #0b3a8a;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.22);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.18);
  transform: translateY(-1px);
}

.activity-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 12px;
}

.activity-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 14px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.activity-main {
  min-width: 0;
  flex: 1;
}

.activity-name {
  font-weight: 900;
  color: #ffffff;
}

.activity-meta {
  margin-top: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.82);
}

.activity-note {
  margin-top: 6px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.74);
  line-height: 1.45;
}

.activity-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.small-btn {
  min-width: 42px;
  min-height: 40px;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

.small-btn:hover {
  background: rgba(255, 255, 255, 0.18);
  transform: translateY(-1px);
}

.small-btn.danger {
  color: #fecaca;
  border-color: rgba(254, 202, 202, 0.28);
  background: rgba(127, 29, 29, 0.24);
}

.small-btn.danger:hover {
  background: rgba(127, 29, 29, 0.34);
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
</style>