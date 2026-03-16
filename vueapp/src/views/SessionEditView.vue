<script setup lang="ts">
import { onMounted, ref, computed } from "vue";
import { useRoute, useRouter, RouterLink } from "vue-router";
import { useStudySessionsStore } from "../store/StudySessionStore";

type Block = {
  id: number;
  name: string;
  minutes: number;
};

const route = useRoute();
const router = useRouter();
const store = useStudySessionsStore();

const userId = 1;
const sessionId = Number(route.params.id);

const name = ref("");
const courseCode = ref("");
const sessionDate = ref("");
const startTime = ref("");
const endTime = ref("");
const focusMinutes = ref(25);
const breakMinutes = ref(5);
const notes = ref("");
const error = ref<string | null>(null);

// UI-only blocks for now.
// Persist later with a StudySessionBlock entity/table.
const blocks = ref<Block[]>([
  { id: 1, name: "Warm-up", minutes: 5 },
  { id: 2, name: "Practice questions", minutes: 25 },
  { id: 3, name: "Review mistakes", minutes: 15 },
  { id: 4, name: "Summary notes", minutes: 15 },
]);

const newBlockName = ref("");
const newBlockMinutes = ref<number | null>(10);

const session = computed(() =>
  store.sessions.find((s) => s.id === sessionId),
);

function calcDuration(start: string, end: string) {
  const startParts = start.split(":");
  const endParts = end.split(":");

  if (startParts.length < 2 || endParts.length < 2) {
    return -1;
  }

  const sh = Number(startParts[0]);
  const sm = Number(startParts[1]);
  const eh = Number(endParts[0]);
  const em = Number(endParts[1]);

  if ([sh, sm, eh, em].some((n) => Number.isNaN(n))) {
    return -1;
  }

  return eh * 60 + em - (sh * 60 + sm);
}

function moveUp(index: number) {
  if (index <= 0) return;

  const current = blocks.value[index];
  const previous = blocks.value[index - 1];

  if (!current || !previous) return;

  blocks.value[index - 1] = current;
  blocks.value[index] = previous;
}

function moveDown(index: number) {
  if (index >= blocks.value.length - 1) return;

  const current = blocks.value[index];
  const next = blocks.value[index + 1];

  if (!current || !next) return;

  blocks.value[index + 1] = current;
  blocks.value[index] = next;
}

function addBlock() {
  if (!newBlockName.value.trim() || !newBlockMinutes.value || newBlockMinutes.value <= 0) {
    return;
  }

  blocks.value.push({
    id: Date.now(),
    name: newBlockName.value.trim(),
    minutes: newBlockMinutes.value,
  });

  newBlockName.value = "";
  newBlockMinutes.value = 10;
}

function removeBlock(id: number) {
  blocks.value = blocks.value.filter((b) => b.id !== id);
}

async function saveSession() {
  error.value = null;

  if (
    !name.value.trim() ||
    !courseCode.value.trim() ||
    !sessionDate.value ||
    !startTime.value ||
    !endTime.value
  ) {
    error.value = "Please complete all required fields.";
    return;
  }

  if (focusMinutes.value <= 0) {
    error.value = "Focus time must be greater than 0.";
    return;
  }

  if (breakMinutes.value < 0) {
    error.value = "Break time cannot be negative.";
    return;
  }

  const durationMinutes = calcDuration(startTime.value, endTime.value);
  if (durationMinutes <= 0) {
    error.value = "End time must be later than start time.";
    return;
  }

  try {
    await store.updateSession(sessionId, {
      userId,
      name: name.value.trim(),
      courseCode: courseCode.value.trim(),
      notes: notes.value.trim(),
      sessionDate: sessionDate.value,
      startTime: startTime.value,
      endTime: endTime.value,
      durationMinutes,
      focusMinutes: focusMinutes.value,
      breakMinutes: breakMinutes.value,
      subjects: [],
    });

    router.push(`/sessions/${sessionId}/summary`);
  } catch {
    error.value = store.error ?? "Failed to save session.";
  }
}

onMounted(async () => {
  if (!store.sessions.length) {
    await store.fetchSessions(userId);
  }

  if (session.value) {
    name.value = session.value.name;
    courseCode.value = session.value.courseCode;
    sessionDate.value = session.value.sessionDate;
    startTime.value = session.value.startTime ?? "";
    endTime.value = session.value.endTime ?? "";
    focusMinutes.value = session.value.focusMinutes ?? 25;
    breakMinutes.value = session.value.breakMinutes ?? 5;
    notes.value = session.value.notes ?? "";
  }
});
</script>

<template>
  <main class="page">
    <h1 class="page-title">Edit Session</h1>
    <p class="page-subtitle">
      Edit the session details and reorder activities before starting focus mode.
    </p>

    <div class="layout">
      <section class="card">
        <h2 class="card-title">Session Settings</h2>

        <div class="form-grid">
          <div class="form-row">
            <label class="label" for="name">Session Name</label>
            <input id="name" v-model="name" class="input" type="text" />
          </div>

          <div class="form-row">
            <label class="label" for="courseCode">Course Code</label>
            <input id="courseCode" v-model="courseCode" class="input" type="text" />
          </div>

          <div class="form-row">
            <label class="label" for="sessionDate">Date</label>
            <input id="sessionDate" v-model="sessionDate" class="input" type="date" />
          </div>

          <div class="form-row">
            <label class="label" for="startTime">Start Time</label>
            <input id="startTime" v-model="startTime" class="input" type="time" />
          </div>

          <div class="form-row">
            <label class="label" for="endTime">End Time</label>
            <input id="endTime" v-model="endTime" class="input" type="time" />
          </div>

          <div class="form-row">
            <label class="label" for="focusMinutes">Focus Time</label>
            <input
              id="focusMinutes"
              v-model.number="focusMinutes"
              class="input"
              type="number"
              min="1"
            />
          </div>

          <div class="form-row">
            <label class="label" for="breakMinutes">Break Time</label>
            <input
              id="breakMinutes"
              v-model.number="breakMinutes"
              class="input"
              type="number"
              min="0"
            />
          </div>

          <div class="form-row">
            <label class="label" for="notes">Notes</label>
            <textarea id="notes" v-model="notes" class="textarea"></textarea>
          </div>
        </div>

        <p v-if="error" class="error">{{ error }}</p>

        <div class="actions">
          <button class="btn btn--ghost" type="button" @click="saveSession">
            Save plan
          </button>
          <RouterLink class="btn btn--primary" to="/focus">
            Start focus mode
          </RouterLink>
        </div>
      </section>

      <section class="card">
        <h2 class="card-title">Activities</h2>

        <ul class="blocks">
          <li v-for="(block, index) in blocks" :key="block.id" class="block">
            <div>
              <div class="block-title">{{ block.name }}</div>
              <div class="block-meta">{{ block.minutes }} min</div>
            </div>

            <div class="block-actions">
              <button class="mini-btn" type="button" @click="moveUp(index)">↑</button>
              <button class="mini-btn" type="button" @click="moveDown(index)">↓</button>
              <button class="mini-btn mini-btn--danger" type="button" @click="removeBlock(block.id)">
                Remove
              </button>
            </div>
          </li>
        </ul>

        <h2 class="card-title" style="margin-top: 18px;">Add Activity</h2>

        <div class="field">
          <label for="blockName">Block name</label>
          <input
            id="blockName"
            v-model="newBlockName"
            class="input"
            type="text"
            placeholder="e.g., Flashcards"
          />
        </div>

        <div class="field">
          <label for="blockMinutes">Minutes</label>
          <input
            id="blockMinutes"
            v-model.number="newBlockMinutes"
            class="input"
            type="number"
            placeholder="10"
            min="1"
          />
        </div>

        <button class="btn btn--primary" type="button" @click="addBlock">Add</button>
      </section>
    </div>
  </main>
</template>

<style scoped>
.page-title {
  margin: 0 0 6px;
  color: #fff;
}

.page-subtitle {
  margin: 0 0 18px;
  color: rgba(255, 255, 255, 0.85);
}

.layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

@media (min-width: 960px) {
  .layout {
    grid-template-columns: 1.5fr 1fr;
  }
}

.card-title {
  margin: 0 0 12px;
  color: #fff;
}

.blocks {
  list-style: none;
  padding: 0;
  margin: 0;
}

.block {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.08);
  margin-bottom: 10px;
  align-items: center;
}

.block-title {
  font-weight: 800;
  color: #fff;
}

.block-meta {
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
}

.block-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.mini-btn {
  padding: 8px 10px;
  border-radius: 10px;
  font-weight: 800;
  border: none;
  cursor: pointer;
}

.mini-btn--danger {
  background: rgba(239, 68, 68, 0.15);
  color: #fff;
}

.field {
  margin-bottom: 12px;
}

label {
  display: block;
  font-weight: 700;
  margin-bottom: 6px;
  color: #fff;
}

.input {
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(0, 0, 0, 0.12);
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 12px;
}

.btn {
  padding: 10px 14px;
  border-radius: 10px;
  font-weight: 800;
  border: 0;
  cursor: pointer;
}

.btn--primary {
  background: #0b3b86;
  color: #fff;
}

.btn--ghost {
  background: rgba(11, 59, 134, 0.1);
  color: #0b3b86;
}

.error {
  color: #fecaca;
  margin-top: 12px;
  font-weight: 800;
}
</style>