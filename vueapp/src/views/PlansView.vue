<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "../store/store";

/**
 * Plans page
 * Shows saved study plans and allows users to open, start, or delete them.
 */

type StudyPlan = {
  planId: number;
  userId: number;
  title: string;
  goal?: string | null;
  note?: string | null;
  totalMinutes: number;
  createdAt?: string | null;
};

const router = useRouter();
const store = useStore();

const userId = store.userID || 1;

const loading = ref(true);
const error = ref<string | null>(null);
const plans = ref<StudyPlan[]>([]);

/**
 * Loads all saved plans for the current user.
 */
async function loadPlans() {
  try {
    loading.value = true;
    error.value = null;

    const res = await fetch(`http://localhost:8080/api/plans?userId=${userId}`);
    const text = await res.text();

    if (!res.ok) {
      throw new Error(text || "Failed to load plans.");
    }

    plans.value = JSON.parse(text);
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to load plans.";
  } finally {
    loading.value = false;
  }
}

/**
 * Starts a new study session from the selected plan.
 */
async function startPlan(planId: number) {
  try {
    error.value = null;

    const res = await fetch(
      `http://localhost:8080/api/plans/${planId}/start-session?userId=${userId}`,
      {
        method: "POST",
      },
    );

    const text = await res.text();

    if (!res.ok) {
      throw new Error(text || "Failed to start session from plan.");
    }

    const createdSession = JSON.parse(text);
    router.push(`/sessions/${createdSession.sessionId}/edit`);
  } catch (e: unknown) {
    error.value =
      e instanceof Error ? e.message : "Failed to start session from plan.";
  }
}

/**
 * Deletes the selected plan from the user's saved plans.
 */
async function deletePlan(planId: number) {
  try {
    error.value = null;

    const res = await fetch(
      `http://localhost:8080/api/plans/${planId}?userId=${userId}`,
      {
        method: "DELETE",
      },
    );

    if (!res.ok) {
      throw new Error("Failed to delete plan.");
    }

    plans.value = plans.value.filter((plan) => plan.planId !== planId);
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to delete plan.";
  }
}

onMounted(loadPlans);
</script>

<template>
  <main class="page plans-page">
    <div class="plans-header">
      <h1 class="page-title">Plans</h1>
      <p class="page-subtitle">
        Reusable plans for sessions you want to run again.
      </p>
    </div>

    <section class="plans-card" :aria-busy="loading ? 'true' : 'false'">
      <div class="row">
        <h2 class="card-title">Saved Plans</h2>
        <RouterLink class="btn-small" to="/sessions/new">New Plan</RouterLink>
      </div>

      <div class="tip-box">
        Save a session as a plan from the session editor, then reuse it here anytime.
      </div>

      <div v-if="loading" class="info">Loading plans...</div>

      <div v-else-if="error" class="error" role="alert">
        {{ error }}
      </div>

      <div v-else-if="plans.length === 0" class="empty">
        No saved plans yet. Create a session first, then choose
        <strong>Save as Plan</strong>.
      </div>

      <ul v-else class="list">
        <li v-for="plan in plans" :key="plan.planId" class="list-item">
          <div class="plan-main">
            <RouterLink class="link" :to="`/plans/${plan.planId}`">
              {{ plan.title }}
            </RouterLink>
            <span class="muted">{{ plan.totalMinutes }} min</span>
          </div>

          <div class="plan-actions">
            <button
              class="btn-small"
              type="button"
              :aria-label="`Start session from ${plan.title}`"
              @click="startPlan(plan.planId)"
            >
              Start Session
            </button>

            <button
              class="btn-danger"
              type="button"
              :aria-label="`Delete ${plan.title}`"
              @click="deletePlan(plan.planId)"
            >
              Delete
            </button>
          </div>
        </li>
      </ul>
    </section>
  </main>
</template>

<style scoped>
.plans-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.plans-header {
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

.plans-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.card-title {
  margin: 0;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
  flex: 1;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
  flex-wrap: nowrap;
}

.tip-box {
  margin-bottom: 16px;
  padding: 12px 14px;
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  color: rgba(255, 255, 255, 0.88);
  line-height: 1.5;
  font-size: 14px;
}

.info,
.empty {
  color: #ffffff;
  font-weight: 700;
  line-height: 1.5;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
  line-height: 1.5;
}

.list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.list-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  margin-bottom: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.plan-main {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.plan-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.link {
  color: #ffffff;
  font-weight: 800;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.muted {
  color: rgba(255, 255, 255, 0.76);
  font-size: 14px;
  font-weight: 600;
}

.btn-small,
.btn-danger {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 14px;
  font-size: 14px;
  font-weight: 900;
  border-radius: 999px;
  text-decoration: none;
  cursor: pointer;
  white-space: nowrap;
  transition:
    background 0.15s ease,
    transform 0.15s ease,
    border-color 0.15s ease;
}

.btn-small {
  background: #ffffff;
  color: #0b3a8a;
  border: none;
}

.btn-small:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-danger {
  background: rgba(239, 68, 68, 0.18);
  color: #ffffff;
  border: 1px solid rgba(239, 68, 68, 0.32);
}

.btn-danger:hover {
  background: rgba(239, 68, 68, 0.28);
  transform: translateY(-1px);
}

.link:focus-visible,
.btn-small:focus-visible,
.btn-danger:focus-visible {
  outline: 3px solid rgba(255, 255, 255, 0.85);
  outline-offset: 2px;
}

@media (max-width: 700px) {
  .row {
    flex-wrap: wrap;
    align-items: flex-start;
  }
}
</style>