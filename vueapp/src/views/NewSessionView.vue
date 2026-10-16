<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "../store/store";
import SuggestionsView from "./SuggestionsView.vue";
import type { Course } from "../types/General.types";
import axios from "axios";

// This file handles the page where users can set up a new study session, either by generating AI suggestions or creating one manually.

const router = useRouter();
const store = useStore();

const userId = computed(() => {
  return store.userID;
});
const course = ref<Course>();

const generateSuggesstions = ref<boolean>(false);

const userCourses = computed(() => {
  return store.dashConfig.courseList;
});

const duration = ref<number>(60);
const energyLevel = ref<string>("Medium");
const goal = ref<string>("Exam prep");

const loading = ref(false);
const error = ref<string | null>(null);

async function createManualSession() {
  try {
    error.value = null;

    const parameters = {
      userId: userId.value,
      courseId: course.value?.course_id,
      planId: null,
      title: "New Session",
      status: "ACTIVE",
      totalMinutes: 60,
    };

    const res = await axios.post(
      "http://localhost:8080/api/study-sessions",
      parameters,
    );

    const created = await res.data;

    router.push(`/sessions/${created.sessionId}/edit`);
  } catch (e: any) {
    error.value = e.message;
  }
}

function goToAiSuggestions() {
  generateSuggesstions.value = true;
  // router.push("/suggestions");
}
</script>

<template>
  <div v-if="!generateSuggesstions">
    <main class="page new-session-page">
      <div class="new-session-header">
        <h1 class="page-title">New Session</h1>
        <p class="page-subtitle">
          Choose a goal and generate a starting structure.
        </p>
      </div>

      <section class="new-session-card">
        <h2 class="card-title">Session Setup</h2>

        <div class="grid">
          <div class="field">
            <label>Duration (minutes)</label>
            <input
              class="input"
              type="number"
              v-model.number="duration"
              min="1"
            />
          </div>

          <div class="field">
            <label>Energy level</label>
            <select class="input" v-model="energyLevel">
              <option>Low</option>
              <option>Medium</option>
              <option>High</option>
            </select>
          </div>

          <div class="field">
            <label>Course</label>
            <select
              v-model="course"
              class="input"
              data-cy="course-select"
              required
            >
              <option v-for="course in userCourses" :value="course">
                {{ course.course_code }}
              </option>
            </select>
          </div>

          <div class="field">
            <label>Goal / output</label>
            <input class="input" type="text" v-model="goal" />
          </div>
        </div>

        <div v-if="error" class="error">
          {{ error }}
        </div>

        <div class="actions">
          <button
            class="btn-primary"
            type="button"
            @click="goToAiSuggestions"
            data-cy="use-ai-suggestions"
          >
            Use AI Suggestions
          </button>

          <button
            class="btn-ghost"
            data-cy="create-manual-session"
            @click="createManualSession"
          >
            Create Manually
          </button>
        </div>
      </section>
    </main>
  </div>

  <div v-else-if="generateSuggesstions && course != undefined">
    <SuggestionsView
      :course="course"
      :energy-level="energyLevel"
      :duration="duration"
      :goal="goal"
    />
  </div>
</template>

<style scoped>
.new-session-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.new-session-header {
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

.new-session-card {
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

.grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

@media (min-width: 900px) {
  .grid {
    grid-template-columns: 1fr 1fr;
  }

  .grid-span {
    grid-column: span 2;
  }
}

.field label {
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

select.input option {
  color: #0f172a;
}

.error {
  margin-top: 16px;
  padding: 12px 14px;
  border-radius: 12px;
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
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

.btn-ghost:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
</style>
