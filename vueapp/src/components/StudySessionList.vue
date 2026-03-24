<template>
  <div class="study-session-list">
    <h2>Study Sessions</h2>

    <button @click="showNewForm = true">+ New Session</button>

    <StudySessionForm
      v-if="showNewForm"
      :user-id="userId"
      @submit="handleCreate"
    />

    <div v-if="store.loading">Loading…</div>
    <div v-else-if="!store.sessions.length">No sessions yet.</div>

    <table v-else>
      <thead>
        <tr>
          <th>Name</th>
          <th>Course</th>
          <th>Date</th>
          <th>Start</th>
          <th>End</th>
          <th>Focus</th>
          <th>Break</th>
          <th>Duration</th>
          <th>Subjects</th>
          <th>From Template?</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="session in store.sessions" :key="session.id">
          <td>{{ session.name }}</td>
          <td>{{ session.courseCode }}</td>
          <td>{{ session.sessionDate }}</td>
          <td>{{ session.startTime ?? "-" }}</td>
          <td>{{ session.endTime ?? "-" }}</td>
          <td>{{ session.focusMinutes ?? "-" }}</td>
          <td>{{ session.breakMinutes ?? "-" }}</td>
          <td>{{ session.durationMinutes ?? "-" }}</td>
          <td>{{ session.subjects.join(", ") }}</td>
          <td>{{ session.templateSourceId ? "Yes" : "No" }}</td>
          <td>
            <button @click="startEdit(session)">Edit</button>
            <button @click="reusePreviousSession(session)">Reuse</button>
            <button @click="saveAsTemplate(session)">Save as Template</button>
            <button class="danger" @click="deleteCurrentSession(session.id)">
              Delete
            </button>
          </td>
        </tr>
      </tbody>
    </table>

    <div class="templates">
      <h3>Reusable Templates</h3>
      <div v-if="!store.templates.length">No templates yet.</div>
      <ul v-else>
        <li v-for="t in store.templates" :key="t.id">
          <span>{{ t.name }} – {{ t.courseCode }} – {{ t.subjects.join(", ") }}</span>
          <button @click="useTemplate(t)">Use Template</button>
        </li>
      </ul>
    </div>

    <div v-if="editingSession">
      <h3>Edit Session</h3>
      <StudySessionForm
        :user-id="userId"
        :initial-data="editingSession"
        @submit="handleUpdate"
      />
    </div>

    <div v-if="store.error" class="error">{{ store.error }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useStudySessionsStore } from "../store/StudySessionStore";
import StudySessionForm from "./StudySessionForm.vue";
import type { StudySession } from "../types/StudySession";

const props = defineProps<{
  userId: number;
}>();

const store = useStudySessionsStore();
const showNewForm = ref(false);
const editingSession = ref<StudySession | null>(null);

onMounted(async () => {
  await store.fetchSessions(props.userId);
  await store.fetchTemplates(props.userId);
});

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
  await store.createSession({
    ...payload,
    userId: props.userId,
    startTime: payload.startTime ?? undefined,
    endTime: payload.endTime ?? undefined,
    durationMinutes: payload.durationMinutes ?? undefined,
    focusMinutes: payload.focusMinutes ?? undefined,
    breakMinutes: payload.breakMinutes ?? undefined,
  });

  showNewForm.value = false;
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
}) {
  if (!editingSession.value) return;

  await store.updateSession(editingSession.value.id, {
    ...payload,
    userId: props.userId,
    startTime: payload.startTime ?? undefined,
    endTime: payload.endTime ?? undefined,
    durationMinutes: payload.durationMinutes ?? undefined,
    focusMinutes: payload.focusMinutes ?? undefined,
    breakMinutes: payload.breakMinutes ?? undefined,
    subjects: payload.subjects,
  });

  editingSession.value = null;
}

function startEdit(session: StudySession) {
  editingSession.value = {
    ...session,
    startTime: session.startTime ?? undefined,
    endTime: session.endTime ?? undefined,
  };
}

async function saveAsTemplate(session: StudySession) {
  const name = window.prompt("Template name:", session.name);
  await store.saveAsTemplate({
    sessionId: session.id,
    userId: props.userId,
    templateName: name ?? session.name,
  });
}

async function useTemplate(t: StudySession) {
  const date = window.prompt(
    "Session date (YYYY-MM-DD):",
    new Date().toISOString().slice(0, 10),
  );
  if (!date) return;

  const time = window.prompt("Start time (HH:MM):", "09:00");

  await store.createFromTemplate({
    templateId: t.id,
    userId: props.userId,
    sessionDate: date,
    startTime: time ?? undefined,
  });
}

async function reusePreviousSession(session: StudySession) {
  const date = window.prompt(
    "New session date (YYYY-MM-DD):",
    new Date().toISOString().slice(0, 10),
  );
  if (!date) return;

  const startTime = window.prompt(
    "Start time (HH:MM):",
    session.startTime ?? "09:00",
  );

  const endTime = window.prompt(
    "End time (HH:MM):",
    session.endTime ?? "10:00",
  );

  await store.reuseSession({
    sourceSession: session,
    userId: props.userId,
    sessionDate: date,
    startTime: startTime ?? undefined,
    endTime: endTime ?? undefined,
  });
}

async function deleteCurrentSession(sessionId: number) {
  const confirmed = window.confirm(
    "Are you sure you want to delete this study session?",
  );
  if (!confirmed) return;

  await store.deleteSession(sessionId, props.userId);

  if (editingSession.value?.id === sessionId) {
    editingSession.value = null;
  }
}
</script>

<style scoped>
.study-session-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.study-session-list table {
  width: 100%;
  border-collapse: collapse;
}

.study-session-list th,
.study-session-list td {
  border: 1px solid #ddd;
  padding: 0.5rem;
}

.templates {
  margin-top: 1.5rem;
}

.error {
  color: red;
  margin-top: 0.5rem;
}

.danger {
  color: #b91c1c;
}
</style>