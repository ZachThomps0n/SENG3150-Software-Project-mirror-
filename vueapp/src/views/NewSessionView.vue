<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import StudySessionForm from "../components/StudySessionForm.vue";
import { useStudySessionsStore } from "../store/StudySessionStore";

const router = useRouter();
const store = useStudySessionsStore();

/*
For now the userId is hardcoded.
Later this should come from authentication.
*/
const userId = 1;

const saving = ref(false);
const error = ref<string | null>(null);

async function handleCreate(payload: {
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

    await store.createSession({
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
      saveAsTemplate: payload.saveAsTemplate,
    });

    // After saving, return to dashboard
    router.push("/dashboard");
  } catch (e: unknown) {
    if (e instanceof Error) {
      error.value = e.message;
    } else {
      error.value = "Failed to create session";
    }
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <main class="page">
    <h1>Create Study Session</h1>

    <p class="subtitle">
      Design your own study plan by setting start time, focus blocks, and breaks.
    </p>

    <StudySessionForm
      :user-id="userId"
      @submit="handleCreate"
    />

    <div v-if="saving" class="info">Saving session...</div>

    <div v-if="error" class="error">
      {{ error }}
    </div>
  </main>
</template>

<style scoped>
.page {
  max-width: 700px;
  margin: auto;
  padding: 20px;
}

.subtitle {
  margin-bottom: 20px;
  color: #555;
}

.info {
  margin-top: 10px;
  color: #2563eb;
}

.error {
  margin-top: 10px;
  color: red;
  font-weight: bold;
}
</style>