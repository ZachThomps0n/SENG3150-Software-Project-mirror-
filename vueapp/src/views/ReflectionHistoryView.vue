<script setup lang="ts">
import { computed, onMounted, ref } from "vue";

type ReflectionItem = {
  reflectionId: number;
  userId: number;
  focusRating: number;
  energyLevel: string;
  workedWell: string;
  improveNext: string;
  notes: string;
  createdAt: string;
};

const reflections = ref<ReflectionItem[]>([]);
const loading = ref(true);
const error = ref("");

const selectedFocusFilter = ref("All");
const selectedEnergyFilter = ref("All");

function clearFilters() {
  selectedFocusFilter.value = "All";
  selectedEnergyFilter.value = "All";
}

function getStoredUserId(): number | null {
  const raw = localStorage.getItem("studybuddy_user");
  if (!raw) return null;
  return JSON.parse(raw).userId ?? null;
}

function formatDate(date: string) {
  return new Date(date).toLocaleDateString("en-AU", {
    year: "numeric",
    month: "long",
    day: "numeric",
  });
}

function formatTime(date: string) {
  return new Date(date).toLocaleTimeString("en-AU", {
    hour: "numeric",
    minute: "2-digit",
  });
}

function formatMonthYear(date: string) {
  return new Date(date).toLocaleDateString("en-AU", {
    year: "numeric",
    month: "long",
  });
}

function getFocusLabel(rating: number) {
  return [
    "Very distracted",
    "Struggled to focus",
    "Average focus",
    "Good focus",
    "Fully focused",
  ][rating - 1] || "Not rated";
}

function safeText(value: string, fallback: string) {
  return value?.trim() ? value : fallback;
}

async function loadReflections() {
  const userId = getStoredUserId();

  if (!userId) {
    error.value = "No logged-in user found.";
    loading.value = false;
    return;
  }

  try {
    const res = await fetch(
      `http://localhost:8080/api/reflections/user/${userId}`,
    );
    if (!res.ok) throw new Error();

    reflections.value = await res.json();
  } catch {
    error.value = "Could not load reflection history.";
  } finally {
    loading.value = false;
  }
}

const filtered = computed(() =>
  reflections.value.filter((r) => {
    const focusMatch =
      selectedFocusFilter.value === "All" ||
      String(r.focusRating) === selectedFocusFilter.value;

    const energyMatch =
      selectedEnergyFilter.value === "All" ||
      r.energyLevel === selectedEnergyFilter.value;

    return focusMatch && energyMatch;
  }),
);

const grouped = computed(() => {
  const map: Record<string, ReflectionItem[]> = {};

  filtered.value.forEach((r) => {
    const key = formatMonthYear(r.createdAt);
    if (!map[key]) map[key] = [];
    map[key].push(r);
  });

  return Object.entries(map);
});

onMounted(loadReflections);
</script>

<template>
  <main class="page history-page">
    <div class="history-header">
      <h1 class="page-title">Reflection History</h1>
      <p class="page-subtitle">
        Review patterns and improve your future study sessions.
      </p>
    </div>

    <!-- STATES -->
    <section v-if="loading" class="card">Loading reflections...</section>
    <section v-else-if="error" class="card error">{{ error }}</section>

    <template v-else>
      <!-- FILTERS -->
      <section class="card">
        <div class="filter-head">
          <h2>Filters</h2>
          <button class="btn-ghost small" @click="clearFilters">
            Clear Filters
          </button>
        </div>

        <div class="filters">
          <select v-model="selectedFocusFilter">
            <option value="All">All Focus</option>
            <option value="1">1</option>
            <option value="2">2</option>
            <option value="3">3</option>
            <option value="4">4</option>
            <option value="5">5</option>
          </select>

          <select v-model="selectedEnergyFilter">
            <option value="All">All Energy</option>
            <option>Low</option>
            <option>Medium</option>
            <option>High</option>
          </select>
        </div>
      </section>

      <!-- EMPTY -->
      <section v-if="grouped.length === 0" class="card">
        No reflections match your filters.
      </section>

      <!-- GROUPED BY MONTH -->
      <section v-else class="groups">
        <div v-for="[month, items] in grouped" :key="month">
          <div class="month-head">
            <h2>{{ month }}</h2>
            <span>{{ items.length }} entries</span>
          </div>

          <div class="list">
            <article v-for="item in items" :key="item.reflectionId" class="card">
              <div class="top">
                <div>
                  <strong>{{ formatDate(item.createdAt) }}</strong>
                  <div class="muted">{{ formatTime(item.createdAt) }}</div>
                </div>

                <span class="pill">
                  {{ item.focusRating }}/5
                </span>
              </div>

              <p class="summary">{{ getFocusLabel(item.focusRating) }}</p>

              <div class="grid">
                <div>
                  <strong>Energy</strong>
                  <p>{{ safeText(item.energyLevel, "Not provided") }}</p>
                </div>

                <div>
                  <strong>Worked well</strong>
                  <p>{{ safeText(item.workedWell, "Not provided") }}</p>
                </div>

                <div>
                  <strong>Improve</strong>
                  <p>{{ safeText(item.improveNext, "Not provided") }}</p>
                </div>

                <div>
                  <strong>Notes</strong>
                  <p>{{ safeText(item.notes, "None") }}</p>
                </div>
              </div>
            </article>
          </div>
        </div>
      </section>
    </template>
  </main>
</template>

<style scoped>
.history-page {
  padding: 24px;
  color: #fff;
}

.card {
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.18);
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 16px;
}

.error {
  background: rgba(127,29,29,0.4);
}

.filter-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filters {
  display: flex;
  gap: 12px;
  margin-top: 10px;
}

select {
  padding: 10px;
  border-radius: 10px;
}

.month-head {
  display: flex;
  justify-content: space-between;
  margin: 20px 0 10px;
}

.list {
  display: grid;
  gap: 12px;
}

.top {
  display: flex;
  justify-content: space-between;
}

.pill {
  background: rgba(255,255,255,0.2);
  padding: 6px 10px;
  border-radius: 999px;
}

.summary {
  margin: 10px 0;
  opacity: 0.85;
}

.grid {
  display: grid;
  gap: 10px;
}

.muted {
  font-size: 13px;
  opacity: 0.7;
}

.btn-ghost.small {
  padding: 8px 12px;
  border-radius: 999px;
}
</style>