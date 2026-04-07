<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";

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
const userId = 1;

const loading = ref(true);
const error = ref<string | null>(null);
const plans = ref<StudyPlan[]>([]);

async function loadPlans() {
  try {
    loading.value = true;
    error.value = null;

    const res = await fetch(`http://localhost:8080/api/plans?userId=${userId}`);

    if (!res.ok) {
      throw new Error("Failed to load plans.");
    }

    plans.value = await res.json();
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : "Failed to load plans.";
  } finally {
    loading.value = false;
  }
}

async function startPlan(planId: number) {
  try {
    const res = await fetch(
      `http://localhost:8080/api/plans/${planId}/start-session?userId=${userId}`,
      {
        method: "POST",
      },
    );

    if (!res.ok) {
      throw new Error("Failed to start session from plan.");
    }

    const createdSession = await res.json();
    router.push(`/sessions/${createdSession.sessionId}/edit`);
  } catch (e) {
    console.error(e);
    error.value = "Failed to start session from plan.";
  }
}

async function deletePlan(planId: number) {
  try {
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
  } catch (e) {
    console.error(e);
    error.value = "Failed to delete plan.";
  }
}

onMounted(loadPlans);
</script>

<template>
  <main class="page plans-page">
    <div class="plans-header">
      <h1 class="page-title">Plans</h1>
      <p class="page-subtitle">Saved plans you can reuse and edit anytime.</p>
    </div>

    <section class="plans-card">
      <div class="row">
        <h2 class="card-title">Saved Plans</h2>
        <RouterLink class="btn-primary" to="/sessions/new">New Plan</RouterLink>
      </div>

      <div v-if="loading" class="info">Loading plans...</div>

      <div v-else-if="error" class="error">
        {{ error }}
      </div>

      <div v-else-if="plans.length === 0" class="empty">
        No saved plans yet. Create a session and save it as a plan.
      </div>

      <ul v-else class="list">
        <li v-for="plan in plans" :key="plan.planId" class="list-item">
          <div class="plan-main">
            <RouterLink class="link" :to="`/plans/${plan.planId}`">
              {{ plan.title }}
            </RouterLink>
            <span class="muted">{{ plan.totalMinutes }} mins</span>
          </div>

          <div class="plan-actions">
            <button class="btn-ghost small" type="button" @click="startPlan(plan.planId)">
              Start Session
            </button>
            <button class="btn-danger small" type="button" @click="deletePlan(plan.planId)">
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
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.info,
.empty {
  color: #ffffff;
  font-weight: 700;
}

.error {
  color: #fecaca;
  background: rgba(127, 29, 29, 0.4);
  border: 1px solid rgba(254, 202, 202, 0.35);
  padding: 12px 14px;
  border-radius: 12px;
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

.btn-primary,
.btn-ghost,
.btn-danger {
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

.btn-danger {
  background: rgba(239, 68, 68, 0.18);
  color: #ffffff;
  border: 1px solid rgba(239, 68, 68, 0.32);
}

.btn-danger:hover {
  background: rgba(239, 68, 68, 0.28);
}

.small {
  padding: 10px 14px;
}
</style>