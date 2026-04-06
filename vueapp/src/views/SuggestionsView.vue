<script setup lang="ts">
import { computed, nextTick, ref, watch } from "vue";
import AIFloatingChat from "../components/AIFloatingChat.vue";
import StudySessionGeneration from "../components/StudySessionGeneration.vue";
import StudySessionDraftEditing from "../components/StudySessionDraftEditing.vue";
import { useStore } from "../store/store";
import { useRouter } from "vue-router";
import SessionEditView from "./SessionEditView.vue";
import type { Course } from "../types/General.types";

const router = useRouter();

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

type SessionActivity = {
  sessionActivityId: number;
  sessionId: number;
  activityName: string;
  durationMinutes: number;
  activityOrder: number;
  note: string | null;
  isCompleted: boolean;
};

type ActivityBlock = {
  id: number;
  name: string;
  minutes: number;
};

const props = defineProps<{
  course: Course;
  energyLevel: string;
  duration: number;
  goal: string;
}>();

const suggestion = ref<PlanItem[]>();

const generateSession = ref<boolean>(true);
const draftPlan = ref<boolean>(false);
const courseId = ref<number>(-1);
const sessionId = ref<number>(-1);

const store = useStore();

const activityBlocks = computed<SessionActivity[]>(() => {
  if (!suggestion.value) return [];
  return suggestion.value.map((s: PlanItem, index: number) => {
    return {
      sessionActivityId: index,
      sessionId: sessionId.value,
      activityName: s.activity,
      durationMinutes: s.duration,
      activityOrder: index,
      note: null,
      isCompleted: false,
    };
  });
});

// watch(
//   () => suggestion.value,
//   (newActivity) => {

//   },
// );

async function addActivity(
  name: string,
  duration: number,
  order: number,
  notes?: string,
) {
  try {
    const res = await fetch("http://localhost:8080/api/session-activities", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        sessionId: sessionId.value,
        activityName: name.trim(),
        durationMinutes: duration,
        activityOrder: order,
        note: notes || null,
        isCompleted: false,
      }),
    });

    if (!res.ok) {
      throw new Error("Failed to add activity.");
    }

    const saved: SessionActivity = await res.json();

    // await saveSessionSilently();

    // newActivityName.value = "";
    // newActivityMinutes.value = 10;
    // newActivityNote.value = "";
  } catch (e: unknown) {
    // error.value = e instanceof Error ? e.message : "Failed to add activity.";
  }
}
/**
 * Placeholder “Apply” action:
 * Later, we connect this to:
 * - a Pinia store (draft plan)
 * - or route to Session Builder with prefilled items
 */

async function toggleViewToEditing(newSuggestion: PlanItem[], cId: number) {
  suggestion.value = newSuggestion;
  courseId.value = cId;
  generateSession.value = false;

  await createAiSession();

  suggestion.value.forEach((s: PlanItem, index: number) => {
    addActivity(s.activity, s.duration, index, s.notes);
  });

  draftPlan.value = true;
}

async function createAiSession() {
  try {
    const res = await fetch("http://localhost:8080/api/study-sessions", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        // userId: store.userID,
        userId: 1,
        courseId: courseId.value,
        planId: null,
        title: "New Session",
        status: "ACTIVE",
        totalMinutes: 60,
      }),
    });

    if (!res.ok) {
      const msg = await res.text();
      throw new Error(msg || "Failed to create session.");
    }

    const created = await res.json();
    sessionId.value = created.sessionId;
    console.log(sessionId.value);
    // router.push(`/sessions/${sessionId.value}/edit`);
  } catch (e: any) {}
}
</script>

<template>
  <div v-if="generateSession">
    <StudySessionGeneration
      @edit-draft="toggleViewToEditing"
      :course="course"
      :energy="energyLevel"
      :duration="duration"
      :goal="goal"
    />
  </div>
  <div v-if="draftPlan && suggestion != null">
    <SessionEditView :sessionId="sessionId" />
  </div>

  <AIFloatingChat />
</template>

<style scoped>
.suggestions {
  color: #fff;
}

.header h1 {
  margin: 0 0 6px;
  color: #fff;
}

.sub {
  margin: 0 0 16px;
  opacity: 0.85;
}

.panel {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
  border-radius: 16px;
}

.controls {
  display: grid;
  grid-template-columns: 170px 160px 160px 1fr auto;
  gap: 12px;
  align-items: end;
}

@media (max-width: 900px) {
  .controls {
    grid-template-columns: 1fr;
  }
}

.field {
  display: grid;
  gap: 6px;
}

.field span {
  font-size: 13px;
  font-weight: 800;
  opacity: 0.9;
}

.field input,
.field select,
.chat-input input {
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(0, 0, 0, 0.16);
  color: #fff;
  padding: 10px 12px;
  outline: none;
}

.field input::placeholder,
.chat-input input::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.grow {
  min-width: 0;
}

.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 12px;
  padding: 11px 14px;
  font-weight: 900;
  cursor: pointer;
}

.btn-primary:hover {
  background: #e5e7eb;
}

.btn-ghost,
.mode-btn,
.close-btn {
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 12px;
  padding: 11px 14px;
  cursor: pointer;
  font-weight: 800;
}

.btn-ghost:hover,
.mode-btn:hover,
.close-btn:hover {
  background: rgba(255, 255, 255, 0.28);
}

.topRow {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.meta {
  opacity: 0.9;
}

.list {
  margin: 0;
  padding-left: 18px;
  display: grid;
  gap: 10px;
}

.item {
  list-style: none;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.name {
  font-weight: 900;
}

.note {
  margin-top: 4px;
  font-size: 13px;
  opacity: 0.85;
}

.mins {
  font-weight: 900;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 14px;
  flex-wrap: wrap;
}

.hint {
  margin: 12px 0 0;
  font-size: 13px;
  opacity: 0.85;
}

/* floating launcher */
.ai-launcher {
  position: fixed;
  right: 22px;
  bottom: 22px;
  width: 68px;
  height: 68px;
  border: none;
  border-radius: 999px;
  background: linear-gradient(180deg, #1d4ed8, #1e40af);
  color: #fff;
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.28);
  cursor: pointer;
  display: grid;
  place-items: center;
  z-index: 1200;
}

.ai-avatar {
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 0.5px;
}

.ai-plus {
  position: absolute;
  right: 8px;
  bottom: 6px;
  width: 22px;
  height: 22px;
  border-radius: 999px;
  background: #fff;
  color: #1d4ed8;
  font-size: 18px;
  font-weight: 900;
  display: grid;
  place-items: center;
  line-height: 1;
}

/* floating chat window */
.ai-chat-window {
  position: fixed;
  right: 22px;
  bottom: 102px;
  width: min(380px, calc(100vw - 32px));
  max-height: 75vh;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(15, 23, 42, 0.94);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(10px);
  z-index: 1199;
}

.ai-chat-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: start;
}

.ai-chat-header h3 {
  margin: 0;
  color: #fff;
  font-size: 20px;
}

.ai-chat-header p {
  margin: 4px 0 0;
  font-size: 12px;
  opacity: 0.8;
  color: #fff;
}

.ai-rule {
  margin: 0;
  font-size: 12px;
  line-height: 1.5;
  opacity: 0.9;
}

.mode-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.chat-box {
  display: grid;
  gap: 10px;
  overflow-y: auto;
  max-height: 280px;
  padding-right: 4px;
}

.chat-msg {
  padding: 10px 12px;
  border-radius: 12px;
  line-height: 1.45;
  font-size: 14px;
}

.chat-msg.assistant {
  background: rgba(255, 255, 255, 0.12);
}

.chat-msg.user {
  background: rgba(29, 78, 216, 0.35);
}

.chat-input {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
}

@media (max-width: 640px) {
  .ai-launcher {
    right: 16px;
    bottom: 16px;
  }

  .ai-chat-window {
    right: 16px;
    bottom: 94px;
  }
}
</style>
