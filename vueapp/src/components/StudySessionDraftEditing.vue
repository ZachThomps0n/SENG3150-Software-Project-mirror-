<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStudySessionsStore } from "../store/StudySessionStore";
import StudySessionForm from "../components/StudySessionForm.vue";
import type { StudySession } from "../types/StudySession";
import { validateLocaleAndSetLanguage } from "typescript";
import axios from "axios";
import { useStore } from "../store/store";

type Energy = "Low" | "Medium" | "High";

type ActivityKey =
  | "Read/skim notes"
  | "Summarise notes"
  | "Flashcards"
  | "Review mistakes"
  | "Practice questions"
  | "Watch lecture/video"
  | "Assignment tasks"
  | "Break/reset";

type PlanItem = {
  activity: ActivityKey;
  duration: number;
  notes?: string;
  key: string | null;
  fileName: string | null;
};

type ActivityBlock = {
  id: number;
  name: string;
  minutes: number;
};

const props = defineProps<{
  activityBlocks: ActivityBlock[];
  courseId: number;
}>();

const filteredActivities = ref<ActivityBlock[]>([...props.activityBlocks]);

const route = useRoute();
const store = useStudySessionsStore();
const mainStore = useStore();

const userId = 1;
const sessionId = Number(route.params.id);

const loading = ref(true);
const saving = ref(false);
const error = ref<string | null>(null);

const newActivityName = ref("");
const newActivityMinutes = ref<number | null>(10);

const server = mainStore.server;

const session = computed<StudySession | undefined>(() =>
  store.sessions.find((s) => s.id === sessionId),
);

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

  props.activityBlocks.forEach((a: ActivityBlock) => {
    duration += a.minutes
  });

  return duration;
})

const initialData = computed(() => {
  //   if (!props.courseId) return undefined;
  console.log(props.courseId);
  return {
    userId: mainStore.userId,
    sessionName: "",
    courseId: props.courseId,
    durationMinutes: sessionTotalDuration.value ,
    // notes: "",
    // Recommended values from AI
    // sessionDate: session.value.sessionDate ?? "",
    // startTime: session.value.startTime ?? "",
    // endTime: session.value.endTime ?? "",
    // breakMinutes: session.value.breakMinutes ?? 5,
    // saveAsTemplate: false,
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
    console.log(payload);

    const parameters = {
      userId: payload.userId,
      planId: 1,
      courseId: props.courseId,
      title: payload.sessionName,
      status: "ACTIVE",
      notes: payload.notes,
      startedAt: payload.startTime,
      totalMinutes: sessionTotalDuration.value + (payload.breakMinutes  ?? 0),
      // breakMinutes: payload.breakMinutes,
    };

    const response = await axios.post(
      server + "/study-sessions/createSession",
      parameters,
    );
    console.log(response.data);
  } catch (e) {
    console.error(e);
  }

  //   try {
  //     saving.value = true;
  //     error.value = null;

  //     await store.updateSession(sessionId, {
  //       userId,
  //       name: payload.name,
  //       courseCode: payload.courseCode,
  //       notes: payload.notes,
  //       sessionDate: payload.sessionDate,
  //       startTime: payload.startTime ?? undefined,
  //       endTime: payload.endTime ?? undefined,
  //       durationMinutes: payload.durationMinutes ?? undefined,
  //       focusMinutes: payload.focusMinutes ?? undefined,
  //       breakMinutes: payload.breakMinutes ?? undefined,
  //       subjects: payload.subjects,
  //     });

  //     router.push("/dashboard");
  //   } catch (e: unknown) {
  //     error.value = e instanceof Error ? e.message : "Failed to update session.";
  //   } finally {
  //     saving.value = false;
  //   }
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

function addActivity() {
  if (
    !newActivityName.value.trim() ||
    !newActivityMinutes.value ||
    newActivityMinutes.value <= 0
  ) {
    return;
  }

  filteredActivities.value = [
    ...filteredActivities.value,
    {
      id: Date.now(),
      name: newActivityName.value.trim(),
      minutes: newActivityMinutes.value,
    },
  ];

  newActivityName.value = "";
  newActivityMinutes.value = 10;
}

function removeActivity(id: number) {
  filteredActivities.value = props.activityBlocks.filter(
    (block) => block.id !== id,
  );
}
</script>
<template>
  <main class="page edit-session-page">
    <div class="edit-session-header">
      <h1 class="page-title">Edit Session</h1>
      <p class="page-subtitle">
        You can reorder and edit blocks before starting focus mode.
      </p>
    </div>

    <!-- <div class="layout">
      <section class="edit-card">
        <h2 class="card-title">Session Blocks</h2>
      </section>
    </div> -->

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
