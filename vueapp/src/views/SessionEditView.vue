<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStudySessionsStore } from "../store/StudySessionStore";
import StudySessionForm from "../components/StudySessionForm.vue";
import type { StudySession } from "../types/StudySession";

type ActivityBlock = {
  id: number;
  name: string;
  minutes: number;
};

const route = useRoute();
const router = useRouter();
const store = useStudySessionsStore();

const userId = 1;
const sessionId = Number(route.params.id);

const loading = ref(true);
const saving = ref(false);
const error = ref<string | null>(null);

const activityBlocks = ref<ActivityBlock[]>([
  { id: 1, name: "Warm-up", minutes: 5 },
  { id: 2, name: "Practice questions", minutes: 25 },
  { id: 3, name: "Review mistakes", minutes: 15 },
  { id: 4, name: "Summary notes", minutes: 15 },
]);

const newActivityName = ref("");
const newActivityMinutes = ref<number | null>(10);

const session = computed<StudySession | undefined>(() =>
  store.sessions.find((s) => s.id === sessionId),
);

const initialData = computed(() => {
  if (!session.value) return undefined;

  return {
    userId: session.value.userId,
    name: session.value.name,
    courseCode: session.value.courseCode,
    notes: session.value.notes ?? "",
    sessionDate: session.value.sessionDate,
    startTime: session.value.startTime ?? "",
    endTime: session.value.endTime ?? "",
    durationMinutes: session.value.durationMinutes ?? null,
    focusMinutes: session.value.focusMinutes ?? 25,
    breakMinutes: session.value.breakMinutes ?? 5,
    subjects: session.value.subjects ?? [],
    saveAsTemplate: false,
  };
});

async function loadSession() {
  try {
    loading.value = true;
    error.value = null;

    if (!store.sessions.length) {
      await store.fetchSessions(userId);
    }

    if (!session.value) {
      error.value = "Session not found.";
    }
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to load session.";
  } finally {
    loading.value = false;
  }
}

async function handleUpdate(payload: {
  userId: number;
  name: string;
  courseCode: string;
  notes?: string;
  sessionDate: string;
  startTime?: string | null;
  endTime?: string | null;
  durationMinutes?: number | null;
  focusMinutes?: number | null;
  breakMinutes?: number | null;
  subjects: string[];
  saveAsTemplate?: boolean;
}) {
  try {
    saving.value = true;
    error.value = null;

    await store.updateSession(sessionId, {
      userId,
      name: payload.name,
      courseCode: payload.courseCode,
      notes: payload.notes,
      sessionDate: payload.sessionDate,
      startTime: payload.startTime ?? undefined,
      endTime: payload.endTime ?? undefined,
      durationMinutes: payload.durationMinutes ?? undefined,
      focusMinutes: payload.focusMinutes ?? undefined,
      breakMinutes: payload.breakMinutes ?? undefined,
      subjects: payload.subjects,
    });

    router.push("/dashboard");
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to update session.";
  } finally {
    saving.value = false;
  }
}

function moveUp(index: number) {
  if (index <= 0) return;

  const current = activityBlocks.value[index];
  const previous = activityBlocks.value[index - 1];

  if (!current || !previous) return;

  activityBlocks.value[index - 1] = current;
  activityBlocks.value[index] = previous;
}

function moveDown(index: number) {
  if (index >= activityBlocks.value.length - 1) return;

  const current = activityBlocks.value[index];
  const next = activityBlocks.value[index + 1];

  if (!current || !next) return;

  activityBlocks.value[index + 1] = current;
  activityBlocks.value[index] = next;
}

function addActivity() {
  if (
    !newActivityName.value.trim() ||
    !newActivityMinutes.value ||
    newActivityMinutes.value <= 0
  ) {
    return;
  }

  activityBlocks.value.push({
    id: Date.now(),
    name: newActivityName.value.trim(),
    minutes: newActivityMinutes.value,
  });

  newActivityName.value = "";
  newActivityMinutes.value = 10;
}

function removeActivity(id: number) {
  activityBlocks.value = activityBlocks.value.filter((block) => block.id !== id);
}

onMounted(loadSession);
</script>

<template>
  <main class="page">
    <h1>Edit Study Session</h1>
    <p class="subtitle">
      Update your study plan and save the changes to the database.
    </p>

    <div v-if="loading" class="info">Loading session...</div>

    <div v-else-if="error" class="error">
      {{ error }}
    </div>

    <div v-else-if="initialData" class="layout">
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
            v-for="(block, index) in activityBlocks"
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

        <div class="add-activity">
          <h3>Add Activity</h3>

          <label>
            Activity name
            <input
              v-model="newActivityName"
              type="text"
              placeholder="e.g. Flashcards"
            />
          </label>

          <label>
            Minutes
            <input
              v-model.number="newActivityMinutes"
              type="number"
              min="1"
              placeholder="10"
            />
          </label>

          <button type="button" class="primary-btn" @click="addActivity">
            Add Activity
          </button>
        </div>
      </section>
    </div>
  </main>
</template>

<style scoped>
.page {
  max-width: 1100px;
  margin: auto;
  padding: 20px;
}

.subtitle {
  margin-bottom: 20px;
  color: #555;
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

.error {
  margin-top: 12px;
  color: red;
  font-weight: bold;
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
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 12px;
  padding: 12px;
  background: #fafafa;
}

.activity-main {
  min-width: 0;
}

.activity-name {
  font-weight: 700;
}

.activity-meta {
  color: #666;
  font-size: 14px;
  margin-top: 4px;
}

.activity-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.small-btn {
  padding: 8px 10px;
  border: 1px solid #ccc;
  background: white;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 700;
}

.small-btn:hover {
  background: #f3f4f6;
}

.small-btn.danger {
  color: #b91c1c;
  border-color: #ef4444;
}

.add-activity {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid #ddd;
}

.add-activity h3 {
  margin-top: 0;
}

.add-activity label {
  display: block;
  margin-bottom: 12px;
  font-weight: 600;
}

.add-activity input {
  width: 100%;
  margin-top: 6px;
  padding: 10px 12px;
  border: 1px solid #ccc;
  border-radius: 10px;
}

.primary-btn {
  padding: 10px 14px;
  border: none;
  background: #2563eb;
  color: white;
  border-radius: 10px;
  font-weight: 700;
  cursor: pointer;
}

.primary-btn:hover {
  background: #1d4ed8;
}
</style>