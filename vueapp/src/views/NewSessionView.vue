<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useStudySessionsStore } from "../store/StudySessionStore";

const router = useRouter();
const store = useStudySessionsStore();

// Replace later with auth/session user id
const userId = 1;

const name = ref("");
const courseCode = ref("");
const sessionDate = ref(new Date().toISOString().slice(0, 10));
const startTime = ref("09:00");
const endTime = ref("10:00");
const focusMinutes = ref(25);
const breakMinutes = ref(5);
const notes = ref("");
const subjectsInput = ref("");
const saveAsTemplate = ref(false);
const error = ref<string | null>(null);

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

async function createSession() {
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

  const subjects = subjectsInput.value
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);

  try {
    const created = await store.createSession({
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
      subjects,
      saveAsTemplate: saveAsTemplate.value,
    });

    router.push(`/sessions/${created.id}/edit`);
  } catch {
    error.value = store.error ?? "Failed to create session.";
  }
}
</script>

<template>
  <main class="page">
    <section class="card">
      <h1 class="card-title">Create New Study Plan</h1>
      <p class="card-subtitle">
        Build a session from scratch and save it for later.
      </p>

      <div class="form-grid">
        <div class="form-row">
          <label class="label" for="name">Session Name *</label>
          <input
            id="name"
            v-model="name"
            class="input"
            type="text"
            placeholder="Exam Revision"
          />
        </div>

        <div class="form-row">
          <label class="label" for="courseCode">Course Code *</label>
          <input
            id="courseCode"
            v-model="courseCode"
            class="input"
            type="text"
            placeholder="COMP2230"
          />
        </div>

        <div class="form-row">
          <label class="label" for="sessionDate">Date *</label>
          <input id="sessionDate" v-model="sessionDate" class="input" type="date" />
        </div>

        <div class="form-row">
          <label class="label" for="startTime">Start Time *</label>
          <input id="startTime" v-model="startTime" class="input" type="time" />
        </div>

        <div class="form-row">
          <label class="label" for="endTime">End Time *</label>
          <input id="endTime" v-model="endTime" class="input" type="time" />
        </div>

        <div class="form-row">
          <label class="label" for="focusMinutes">Focus Time (minutes) *</label>
          <input
            id="focusMinutes"
            v-model.number="focusMinutes"
            class="input"
            type="number"
            min="1"
          />
        </div>

        <div class="form-row">
          <label class="label" for="breakMinutes">Break Time (minutes) *</label>
          <input
            id="breakMinutes"
            v-model.number="breakMinutes"
            class="input"
            type="number"
            min="0"
          />
        </div>

        <div class="form-row">
          <label class="label" for="subjects">Subjects</label>
          <input
            id="subjects"
            v-model="subjectsInput"
            class="input"
            type="text"
            placeholder="Algorithms, Revision"
          />
        </div>

        <div class="form-row">
          <label class="label" for="notes">Notes</label>
          <textarea id="notes" v-model="notes" class="textarea"></textarea>
        </div>

        <div class="form-row">
          <label>
            <input v-model="saveAsTemplate" type="checkbox" />
            Save as reusable template
          </label>
        </div>
      </div>

      <p v-if="error" class="error">{{ error }}</p>

      <div class="actions">
        <button class="btn-ghost" type="button" @click="router.push('/dashboard')">
          Cancel
        </button>
        <button class="btn-primary" type="button" @click="createSession">
          Create Session
        </button>
      </div>
    </section>
  </main>
</template>

<style scoped>
.error {
  color: #b91c1c;
  margin-top: 12px;
  font-weight: 800;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 14px;
}
</style>