<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "../store/store";

/**
 * Plan Details page
 * Lets users view and update a saved study plan,
 * review its activity blocks, and start a new session from it.
 */

type StudyPlan = {
  planId: number;
  userId: number;
  title: string;
  goal?: string | null;
  note?: string | null;
  totalMinutes: number;
  createdAt?: string | null;
  sessionsCompleted?: number;
};

type PlanActivity = {
  planActivityId: number;
  planId: number;
  activityName: string;
  durationMinutes: number;
  activityOrder: number;
  note?: string | null;
};

const route = useRoute();
const router = useRouter();
const store = useStore();

const userId = store.userID || 1;
const planId = Number(route.params.id);

const loading = ref(true);
const saving = ref(false);
const error = ref<string | null>(null);
const success = ref<string | null>(null);

const plan = ref<StudyPlan | null>(null);
const activities = ref<PlanActivity[]>([]);

const title = ref("");
const goal = ref("");
const note = ref("");

/**
 * Blocks are always displayed in their saved order.
 */
const sortedActivities = computed(() =>
  [...activities.value].sort((a, b) => a.activityOrder - b.activityOrder),
);

/**
 * Total duration is calculated from the plan blocks.
 */
const totalMinutes = computed(() =>
  activities.value.reduce((sum, activity) => sum + activity.durationMinutes, 0),
);

/**
 * Loads the selected plan and its activities.
 */
async function loadPlan() {
  try {
    loading.value = true;
    error.value = null;
    success.value = null;

    const planRes = await fetch(
      `http://localhost:8080/api/plans/${planId}?userId=${userId}`,
    );

    if (!planRes.ok) {
      throw new Error("Failed to load plan.");
    }

    const planData: StudyPlan = await planRes.json();
    plan.value = planData;

    title.value = planData.title;
    goal.value = planData.goal ?? "";
    note.value = planData.note ?? "";

    const activitiesRes = await fetch(
      `http://localhost:8080/api/plan-activities?planId=${planId}`,
    );

    if (!activitiesRes.ok) {
      throw new Error("Failed to load plan activities.");
    }

    activities.value = await activitiesRes.json();
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to load plan.";
  } finally {
    loading.value = false;
  }
}

/**
 * Saves changes made to the plan information.
 */
async function saveChanges() {
  try {
    saving.value = true;
    error.value = null;
    success.value = null;

    const res = await fetch(`http://localhost:8080/api/plans/${planId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        planId,
        userId,
        title: title.value.trim(),
        goal: goal.value.trim() || null,
        note: note.value.trim() || null,
        totalMinutes: totalMinutes.value,
      }),
    });

    if (!res.ok) {
      throw new Error("Failed to update plan.");
    }

    success.value = "Plan changes saved.";
    await loadPlan();
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to update plan.";
  } finally {
    saving.value = false;
  }
}

/**
 * Starts a new study session based on this plan.
 */
async function startSessionFromPlan() {
  try {
    error.value = null;
    success.value = null;

    const res = await fetch(
      `http://localhost:8080/api/plans/${planId}/start-session?userId=${userId}`,
      {
        method: "POST",
      },
    );

    if (!res.ok) {
      throw new Error("Failed to start session.");
    }

    const createdSession = await res.json();
    router.push(`/sessions/${createdSession.sessionId}/edit`);
  } catch (e: unknown) {
    console.error(e);
    error.value = e instanceof Error ? e.message : "Failed to start session from plan.";
  }
}

onMounted(loadPlan);
</script>

<template>
  <main class="page plan-details-page">
    <div class="plan-header">
      <h1 class="page-title">Plan Details</h1>
      <p class="page-subtitle">
        Review or update this plan before starting a new session.
      </p>
    </div>

    <div v-if="loading" class="info" aria-busy="true">Loading plan...</div>

    <div v-else-if="error" class="error" role="alert">
      {{ error }}
    </div>

    <div v-else class="layout">
      <section class="plan-card">
        <h2 class="card-title">Plan Info</h2>

        <div class="field">
          <label for="plan-title">Plan name</label>
          <input id="plan-title" v-model="title" class="input" type="text" />
        </div>

        <div class="field">
          <label for="plan-goal">Goal</label>
          <input
            id="plan-goal"
            v-model="goal"
            class="input"
            type="text"
            placeholder="Optional goal"
          />
        </div>

        <div class="field">
          <label for="plan-note">Note</label>
          <input
            id="plan-note"
            v-model="note"
            class="input"
            type="text"
            placeholder="Optional note"
          />
        </div>

        <div class="field">
          <label for="plan-duration">Total duration (minutes)</label>
          <input
            id="plan-duration"
            class="input"
            type="number"
            :value="totalMinutes"
            readonly
            aria-readonly="true"
          />
          <p class="helper-text">
            This is calculated automatically from the activity blocks below.
          </p>
        </div>

        <div class="actions">
          <button
            class="btn-ghost"
            type="button"
            :disabled="saving"
            @click="saveChanges"
          >
            {{ saving ? "Saving..." : "Save Changes" }}
          </button>

          <button
            class="btn-primary"
            type="button"
            :disabled="saving"
            @click="startSessionFromPlan"
          >
            Start Session
          </button>
        </div>

        <div class="stats-row">
          <div class="stat-box">
            <div class="stat-label">Sessions completed from this plan</div>
            <div class="stat-value">{{ plan?.sessionsCompleted ?? 0 }}</div>
          </div>
        </div>

        <div v-if="success" class="success" role="status">
          {{ success }}
        </div>
      </section>

      <section class="plan-card">
        <h2 class="card-title">Plan Blocks</h2>

        <div v-if="sortedActivities.length === 0" class="empty-state">
          No blocks have been added to this plan yet.
        </div>

        <ul v-else class="blocks">
          <li
            v-for="block in sortedActivities"
            :key="block.planActivityId"
            class="block"
          >
            <div class="block-title">
              {{ block.activityName }} ({{ block.durationMinutes }} min)
            </div>
            <div v-if="block.note" class="block-note">{{ block.note }}</div>
          </li>
        </ul>
      </section>
    </div>
  </main>
</template>

<style scoped>
.plan-details-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.plan-header {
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
  max-width: 42rem;
}

.layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

@media (min-width: 960px) {
  .layout {
    grid-template-columns: 1.2fr 1fr;
  }
}

.plan-card {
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

.helper-text {
  margin: 8px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.76);
  line-height: 1.4;
}

.blocks {
  list-style: none;
  padding: 0;
  margin: 0;
}

.block {
  padding: 14px;
  border-radius: 14px;
  margin-bottom: 10px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.block-title {
  font-weight: 800;
  line-height: 1.4;
}

.block-note {
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 14px;
  line-height: 1.5;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 16px;
}

.btn-primary,
.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  text-decoration: none;
  border: none;
  cursor: pointer;
  transition:
    background 0.15s ease,
    transform 0.15s ease,
    border-color 0.15s ease;
}

.btn-primary {
  background: #ffffff;
  color: #0b3a8a;
}

.btn-primary:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-ghost:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

.btn-primary:disabled,
.btn-ghost:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-primary:focus-visible,
.btn-ghost:focus-visible,
.input:focus-visible {
  outline: 3px solid rgba(255, 255, 255, 0.85);
  outline-offset: 2px;
}

.stats-row {
  margin-top: 18px;
}

.stat-box {
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 700;
  line-height: 1.4;
}

.stat-value {
  margin-top: 6px;
  font-size: 24px;
  font-weight: 900;
  color: #ffffff;
}

.info,
.success {
  margin-top: 12px;
  font-weight: 700;
  color: #ffffff;
  line-height: 1.5;
}

.success {
  color: #dcfce7;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
  line-height: 1.5;
}

.empty-state {
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.5;
}
</style>