<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useStore } from "../store/store";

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

const userID = computed(() => {
  return store.userID;
});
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

const sortedActivities = computed(() =>
  [...activities.value].sort((a, b) => a.activityOrder - b.activityOrder),
);

const totalMinutes = computed(() =>
  activities.value.reduce((sum, activity) => sum + activity.durationMinutes, 0),
);

async function loadPlan() {
  try {
    loading.value = true;
    error.value = null;

    const planRes = await fetch(
      `http://localhost:8080/api/plans/${planId}?userId=${userID.value}`,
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
        userId: userID.value,
        title: title.value,
        goal: goal.value || null,
        note: note.value || null,
        totalMinutes: totalMinutes.value,
      }),
    });

    if (!res.ok) {
      throw new Error("Failed to update plan.");
    }

    success.value = "Plan updated successfully.";
    await loadPlan();
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to update plan.";
  } finally {
    saving.value = false;
  }
}

async function startSessionFromPlan() {
  try {
    const res = await fetch(
      `http://localhost:8080/api/plans/${planId}/start-session?userId=${userID.value}`,
      {
        method: "POST",
      },
    );

    if (!res.ok) {
      throw new Error("Failed to start session.");
    }

    const createdSession = await res.json();
    router.push(`/sessions/${createdSession.sessionId}/edit`);
  } catch (e) {
    console.error(e);
    error.value = "Failed to start session from plan.";
  }
}

onMounted(loadPlan);
</script>

<template>
  <main class="page plan-details-page">
    <div class="plan-header">
      <h1 class="page-title">Plan Details</h1>
      <p class="page-subtitle">Edit your plan before starting a new session.</p>
    </div>

    <div v-if="loading" class="info">Loading plan...</div>

    <div v-else-if="error" class="error">
      {{ error }}
    </div>

    <div v-else class="layout">
      <section class="plan-card">
        <h2 class="card-title">Plan Info</h2>

        <div class="field">
          <label>Plan name</label>
          <input v-model="title" class="input" type="text" />
        </div>

        <div class="field">
          <label>Goal</label>
          <input
            v-model="goal"
            class="input"
            type="text"
            placeholder="Optional goal"
          />
        </div>

        <div class="field">
          <label>Note</label>
          <input
            v-model="note"
            class="input"
            type="text"
            placeholder="Optional note"
          />
        </div>

        <div class="field">
          <label>Total duration (minutes)</label>
          <input class="input" type="number" :value="totalMinutes" readonly />
        </div>

        <div class="actions">
          <button class="btn-ghost" type="button" @click="saveChanges">
            Save Changes
          </button>
          <button
            class="btn-primary"
            type="button"
            @click="startSessionFromPlan"
          >
            Start Session
          </button>
        </div>

        <div class="stats-row">
          <div class="stat-box">
            <div class="stat-label">Sessions completed</div>
            <div class="stat-value">{{ plan?.sessionsCompleted ?? 0 }}</div>
          </div>
        </div>

        <div v-if="saving" class="info">Saving changes...</div>
        <div v-if="success" class="success">{{ success }}</div>
      </section>

      <section class="plan-card">
        <h2 class="card-title">Blocks</h2>

        <ul class="blocks">
          <li
            v-for="block in sortedActivities"
            :key="block.planActivityId"
            class="block"
          >
            <div class="block-title">
              {{ block.activityName }} ({{ block.durationMinutes }}m)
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
}

.block-note {
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 14px;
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
}

.btn-primary {
  background: #ffffff;
  color: #0b3a8a;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.92);
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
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
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
}
</style>
