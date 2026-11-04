<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "../store/store";
import axios from "axios";

// Session edit page
// Lets users update session details, add activities, reorder them,
// save the session, save it as a reusable plan, and start Focus Mode.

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

const userId = computed(() => {
  return store.userID;
});

const sessionId = ref<number>();

const loading = ref(true);
const saving = ref(false);
const error = ref<string | null>(null);
const success = ref<string | null>(null);

const session = ref<StudySession | null>(null);
const saveSessionAsPlan = ref<boolean>(false);

const title = ref("");
const status = ref("ACTIVE");
const activities = ref<SessionActivity[]>([]);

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
  if (!sessionId.value) {
    error.value = "Session ID is missing.";
    loading.value = false;
    return;
  }

  try {
    loading.value = true;
    error.value = null;
    success.value = null;

    const sessionRes = await axios.get(
      `http://localhost:8080/api/study-sessions/${sessionId.value}?userId=${userId.value}`,
    );

    const sessionData: StudySession = await sessionRes.data;
    session.value = sessionData;

    title.value = sessionData.title;
    status.value = sessionData.status;

    const activitiesRes = await axios.get(
      `http://localhost:8080/api/session-activities?sessionId=${sessionId.value}`,
    );

    const activityData = await activitiesRes.data;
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
  if (!sessionId.value) return;

  try {
    saving.value = true;
    error.value = null;
    success.value = null;

    const parameters = {
      sessionId: sessionId.value,
      userId: userId.value,
      title: title.value,
      status: status.value,
      totalMinutes: totalMinutes.value,
    };

    if (sortedActivities.value.length == 0) {
      success.value = "Please add at least one activity before saving.";
      return;
    }

    const res = await axios.put(
      `http://localhost:8080/api/study-sessions/${sessionId.value}`,
      parameters,
    );

    if (saveSessionAsPlan.value) saveAsPlan();

    success.value = "Session saved.";
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to update session.";
  } finally {
    saving.value = false;
  }
}

async function saveAsPlan() {
  if (!sessionId.value) return;

  try {
    error.value = null;
    success.value = null;

    const res = await axios.post(
      `http://localhost:8080/api/study-sessions/${sessionId.value}/save-as-plan?userId=${userId.value}`,
    );

    // success.value = "Plan saved successfully.";
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to save as plan.";
  }
}

async function addActivity() {
  if (!sessionId.value) return;

  if (
    !newActivityName.value.trim() ||
    !newActivityMinutes.value ||
    newActivityMinutes.value <= 0
  ) {
    error.value = "Please enter an activity name and a valid duration.";
    return;
  }

  try {
    error.value = null;
    success.value = null;

    const nextOrder =
      activities.value.length > 0
        ? Math.max(...activities.value.map((a) => a.activityOrder)) + 1
        : 1;

    const parameters = {
      sessionId: sessionId.value,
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
  if (!sessionId.value) return;

  try {
    error.value = null;
    success.value = null;

    const res = await axios.delete(
      `http://localhost:8080/api/session-activities/${id}`,
    );

    activities.value = activities.value.filter(
      (a) => a.sessionActivityId !== id,
    );

    await saveSessionSilently();
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to remove activity.";
  }
}

async function updateActivity(activity: SessionActivity) {
  try {
    const parameters = {
      sessionId: activity.sessionId,
      activityName: activity.activityName,
      durationMinutes: activity.durationMinutes,
      activityOrder: activity.activityOrder,
      note: activity.note,
      isCompleted: activity.isCompleted,
    };

    const res = await axios.put(
      `http://localhost:8080/api/session-activities/${activity.sessionActivityId}`,
      parameters,
    );
  } catch (e: unknown) {
    error.value =
      e instanceof Error ? e.message : "Failed to re-position activity.";
  }
}

async function saveSessionSilently() {
  const parameters = {
    sessionId: sessionId.value,
    userId: userId.value,
    title: title.value,
    status: status.value,
    totalMinutes: totalMinutes.value,
  };

  axios.put(
    `http://localhost:8080/api/study-sessions/${sessionId.value}`,
    parameters,
  );
}

function moveUp(index: number) {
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
  sortedActivities.value.forEach((a: SessionActivity) => {
    updateActivity(a);
  });
}

function moveDown(index: number) {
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

  sortedActivities.value.forEach((a: SessionActivity) => {
    updateActivity(a);
  });
}

function startFocusMode() {
  if (!sessionId.value) return;
  router.push(`/focus/${sessionId.value}`);
}

onMounted(async () => {
  if (props.sessionActivities) {
    activities.value = props.sessionActivities;
  }

  if (props.sessionId != undefined) {
    sessionId.value = props.sessionId;
  } else if (route.params.id) {
    sessionId.value = Number(route.params.id);
  }

  if (sessionId.value) {
    await loadSession();
  } else {
    loading.value = false;
    error.value = "No session was selected.";
  }
});
</script>

<template>
  <main class="page edit-session-page">
    <div class="edit-session-header">
      <h1 class="page-title">Edit Session</h1>
      <p class="page-subtitle">
        Build your session, organise activities, then start Focus Mode.
      </p>
    </div>

    <div v-if="loading" class="info">Loading session...</div>

    <div v-else-if="error" class="error">
      {{ error }}
    </div>

    <div v-else class="layout">
      <section class="panel step-panel">
        <div class="step-badge">1</div>

        <h2>Session Details</h2>
        <p class="panel-subtitle">Set up your session before starting.</p>

        <div class="field">
          <label>Title</label>
          <input
            v-model="title"
            class="input"
            type="text"
            placeholder="Session title"
            data-cy="session-title"
          />
        </div>

        <div class="field">
          <label>Status</label>
          <select v-model="status" class="input">
            <option value="ACTIVE">Active</option>
            <option value="COMPLETED">Completed</option>
            <option value="DRAFT">Draft</option>
          </select>
        </div>

        <div class="field">
          <label>Total Time</label>
          <input
            class="input"
            type="text"
            :value="`${totalMinutes} minutes`"
            readonly
          />
          <p class="helper-text">
            This updates automatically as you add or remove activities.
          </p>
        </div>

        <div class="field">
          <label style="color: black">Save as Plan</label>
          <div
            class="toggle-wrapper"
            data-cy="save-as-plan-toggle"
            @click="saveSessionAsPlan = !saveSessionAsPlan"
          >
            <div class="toggle" :class="{ active: saveSessionAsPlan }">
              <div class="toggle-thumb"></div>
            </div>
            <span class="toggle-label">{{
              saveSessionAsPlan ? "Yes" : "No"
            }}</span>
          </div>
        </div>

        <div class="actions">
          <button
            class="btn-secondary"
            type="button"
            @click="saveSession"
            data-cy="save-session"
          >
            Save Session
          </button>
          <button
            class="btn-primary"
            type="button"
            @click="startFocusMode"
            data-cy="start-focus-mode"
          >
            Start Focus Mode
          </button>
        </div>

        <div v-if="saving" class="info">Saving...</div>
        <div v-if="success" class="success">{{ success }}</div>
      </section>

      <section class="edit-card step-panel">
        <div class="step-badge">2</div>

        <h2 class="card-title">Add Activity</h2>
        <p class="panel-subtitle">Break your session into smaller tasks.</p>

        <div class="field">
          <label>Activity Name</label>
          <input
            v-model="newActivityName"
            class="input input-dark"
            type="text"
            placeholder="For example: Flashcards"
            data-cy="new-activity-name"
          />
        </div>

        <div class="field">
          <label>Minutes</label>
          <input
            v-model.number="newActivityMinutes"
            class="input input-dark"
            type="number"
            min="1"
            data-cy="new-activity-minutes"
          />
        </div>

        <div class="field">
          <label>Note</label>
          <input
            v-model="newActivityNote"
            class="input input-dark"
            type="text"
            placeholder="Optional note"
          />
        </div>

        <div class="card-actions single-action">
          <button
            type="button"
            class="btn-primary"
            @click="addActivity"
            data-cy="add-activity"
          >
            Add Activity
          </button>
        </div>
      </section>

      <section class="panel step-panel">
        <div class="step-badge">3</div>

        <h2>Activity Order</h2>
        <p class="panel-subtitle">
          Reorder your session so Focus Mode follows the right sequence.
        </p>

        <ul class="activity-list">
          <li
            v-for="(block, index) in sortedActivities"
            :key="block.sessionActivityId"
            class="activity-item"
            data-cy="activity-item"
          >
            <div class="activity-main">
              <div class="activity-name" data-cy="activity-name">
                {{ index + 1 }}. {{ block.activityName }}
              </div>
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
  max-width: 48rem;
  line-height: 1.5;
}

.layout {
  display: grid;
  grid-template-columns: 1.1fr 0.85fr 1fr;
  gap: 20px;
  align-items: start;
}

@media (max-width: 1100px) {
  .layout {
    grid-template-columns: 1fr;
  }
}

.step-panel {
  position: relative;
}

.step-badge {
  position: absolute;
  top: -12px;
  left: 18px;
  width: 34px;
  height: 34px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  font-weight: 900;
  font-size: 15px;
  background: #0b3a8a;
  color: #ffffff;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.2);
}

.panel {
  background: #ffffff;
  border: 1px solid #dbe2ea;
  border-radius: 18px;
  padding: 24px;
  color: #0f172a;
}

.panel h2 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 900;
}

.panel-subtitle {
  margin: 0 0 16px;
  color: #64748b;
  line-height: 1.5;
  font-size: 14px;
}

.edit-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
  color: #ffffff;
}

.card-title {
  margin: 0 0 8px;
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

.input-dark {
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(0, 0, 0, 0.12);
  color: #ffffff;
}

.input-dark::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.input:focus,
.input-dark:focus {
  border-color: rgba(11, 58, 138, 0.35);
  box-shadow: 0 0 0 4px rgba(11, 58, 138, 0.08);
}

.helper-text {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.4;
  color: #64748b;
}

.actions,
.card-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid rgba(15, 23, 42, 0.08);
}

.single-action {
  padding-top: 6px;
  border-top: none;
}

.btn-primary,
.btn-secondary,
.btn-ghost-light {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  text-decoration: none;
  cursor: pointer;
  border: none;
  transition:
    background 0.15s ease,
    transform 0.15s ease,
    border-color 0.15s ease;
}

.btn-primary {
  background: #0b3a8a;
  color: #ffffff;
}

.btn-primary:hover {
  background: #0a3277;
  transform: translateY(-1px);
}

.btn-secondary {
  background: #dbeafe;
  color: #1d4ed8;
}

.btn-secondary:hover {
  background: #c7ddff;
  transform: translateY(-1px);
}

.btn-ghost-light {
  background: #ffffff;
  color: #0f172a;
  border: 1px solid rgba(15, 23, 42, 0.12);
}

.btn-ghost-light:hover {
  background: #f8fafc;
  transform: translateY(-1px);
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
  line-height: 1.4;
}

.activity-actions {
  display: flex;
  gap: 8px;
  align-items: flex-start;
  flex-wrap: wrap;
}

.small-btn {
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #ffffff;
  border-radius: 10px;
  padding: 8px 10px;
  cursor: pointer;
  font-weight: 800;
  transition:
    background 0.15s ease,
    transform 0.15s ease;
}

.small-btn:hover {
  background: #f1f5f9;
  transform: translateY(-1px);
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

.toggle-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  user-select: none;
}

.toggle {
  width: 48px;
  height: 26px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.15);
  border: 1px solid rgba(15, 23, 42, 0.2);
  position: relative;
  transition: background 0.2s ease;
}

.toggle.active {
  background: #1d4ed8;
  border-color: #1d4ed8;
}

.toggle-thumb {
  position: absolute;
  top: 3px;
  left: 3px;
  width: 18px;
  height: 18px;
  border-radius: 999px;
  background: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.15);
  transition: transform 0.2s ease;
}

.toggle.active .toggle-thumb {
  transform: translateX(22px);
}

.toggle-label {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}
</style>
