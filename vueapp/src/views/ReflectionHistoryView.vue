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

const TIMEZONE = "Australia/Sydney";

function getStoredUserId(): number | null {
  const raw = localStorage.getItem("studybuddy_user");
  if (!raw) return null;

  try {
    return JSON.parse(raw).userId ?? null;
  } catch {
    return null;
  }
}

function parseSafeDate(dateString: string): Date | null {
  if (!dateString || dateString === "1970-01-01T00:00:00Z") return null;

  const parsed = new Date(dateString);

  if (Number.isNaN(parsed.getTime())) return null;
  if (parsed.getFullYear() <= 1970) return null;

  return parsed;
}

function formatDate(dateString: string): string {
  const parsed = parseSafeDate(dateString);
  if (!parsed) return "No date available";

  return parsed.toLocaleDateString("en-AU", {
    year: "numeric",
    month: "long",
    day: "numeric",
    timeZone: TIMEZONE,
  });
}

function formatTime(dateString: string): string {
  const parsed = parseSafeDate(dateString);
  if (!parsed) return "";

  return parsed.toLocaleTimeString("en-AU", {
    hour: "numeric",
    minute: "2-digit",
    hour12: true,
    timeZone: TIMEZONE,
  });
}

function formatMonthYear(dateString: string): string {
  const parsed = parseSafeDate(dateString);
  if (!parsed) return "No valid date";

  return parsed.toLocaleDateString("en-AU", {
    year: "numeric",
    month: "long",
    timeZone: TIMEZONE,
  });
}

function getFocusLabel(rating: number): string {
  return (
    [
      "Very distracted",
      "Struggled to focus",
      "Moderately focused",
      "Good focus",
      "Fully focused",
    ][rating - 1] || "Not rated"
  );
}

function safeText(value: string | null | undefined, fallback: string): string {
  return value && value.trim() ? value : fallback;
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

    if (!res.ok) {
      throw new Error("Failed to load reflections.");
    }

    const data: ReflectionItem[] = await res.json();

    reflections.value = [...data].sort((a, b) => {
      const dateA = parseSafeDate(a.createdAt)?.getTime() ?? 0;
      const dateB = parseSafeDate(b.createdAt)?.getTime() ?? 0;
      return dateB - dateA;
    });
  } catch (err) {
    console.error(err);
    error.value = "Could not load reflection history.";
  } finally {
    loading.value = false;
  }
}

const groupedReflections = computed(() => {
  const groups: Record<string, ReflectionItem[]> = {};

  reflections.value.forEach((item) => {
    const key = formatMonthYear(item.createdAt);

    if (!groups[key]) {
      groups[key] = [];
    }

    groups[key].push(item);
  });

  return Object.entries(groups);
});

onMounted(loadReflections);
</script>

<template>
  <main class="page history-page">
    <div class="page-header">
      <h1 class="page-title">Reflection History</h1>
      <p class="page-subtitle">
        Review your past reflections and notice patterns in how you study best.
      </p>
    </div>

    <section v-if="loading" class="history-card">
      <p class="info">Loading reflections...</p>
    </section>

    <section v-else-if="error" class="error">
      {{ error }}
    </section>

    <section v-else-if="groupedReflections.length === 0" class="history-card">
      <p class="empty">No reflections saved yet.</p>
    </section>

    <section v-else class="history-groups">
      <div
        v-for="[month, items] in groupedReflections"
        :key="month"
        class="month-group"
      >
        <div class="month-header">
          <h2 class="month-title">{{ month }}</h2>
          <span class="month-count">
            {{ items.length }} {{ items.length === 1 ? "entry" : "entries" }}
          </span>
        </div>

        <div class="history-list">
          <article
            v-for="item in items"
            :key="item.reflectionId"
            class="history-card"
          >
            <div class="reflection-top">
              <div class="reflection-date-wrap">
                <h3 class="reflection-date">
                  {{ formatDate(item.createdAt) }}
                  <span
                    v-if="formatTime(item.createdAt)"
                    class="reflection-time-inline"
                  >
                    · {{ formatTime(item.createdAt) }}
                  </span>
                </h3>
              </div>

              <span class="rating-pill">{{ item.focusRating }}/5</span>
            </div>

            <p class="focus-summary">{{ getFocusLabel(item.focusRating) }}</p>

            <div class="reflection-grid">
              <div class="detail-block">
                <h4 class="detail-title">Energy</h4>
                <p>{{ safeText(item.energyLevel, "Not provided") }}</p>
              </div>

              <div class="detail-block">
                <h4 class="detail-title">What worked well</h4>
                <p>{{ safeText(item.workedWell, "Not provided") }}</p>
              </div>

              <div class="detail-block">
                <h4 class="detail-title">What to improve</h4>
                <p>{{ safeText(item.improveNext, "Not provided") }}</p>
              </div>

              <div class="detail-block">
                <h4 class="detail-title">Additional notes</h4>
                <p>{{ safeText(item.notes, "None") }}</p>
              </div>
            </div>
          </article>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
.history-page {
  color: var(--white);
}

.history-groups {
  display: grid;
  gap: 24px;
}

.month-group {
  display: grid;
  gap: 12px;
}

.month-header {
  display: flex;
  justify-content: space-between;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.month-title {
  font-size: 2rem;
  font-weight: 900;
  letter-spacing: -0.02em;
  color: var(--white);
}

.month-count {
  font-size: 0.95rem;
  font-weight: 700;
  color: var(--text-muted-on-blue);
}

.history-list {
  display: grid;
  gap: 14px;
}

.history-card {
  background: var(--glass);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  padding: 20px;
}

.reflection-top {
  display: flex;
  justify-content: space-between;
  align-items: start;
  gap: 12px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.reflection-date-wrap {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.reflection-date {
  font-size: 1.25rem;
  font-weight: 900;
  color: var(--white);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.reflection-time-inline {
  font-size: 0.95rem;
  font-weight: 700;
  color: var(--text-muted-on-blue);
}

.rating-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 52px;
  min-height: 38px;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: var(--white);
  font-weight: 900;
}

.focus-summary {
  margin: 0 0 14px;
  color: var(--text-on-blue);
  font-weight: 700;
}

.reflection-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.detail-block {
  padding: 14px;
  border-radius: var(--radius-md);
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.detail-title {
  margin: 0 0 6px;
  font-size: 0.95rem;
  font-weight: 800;
  color: var(--white);
}

.detail-block p {
  margin: 0;
  color: var(--text-muted-on-blue);
  line-height: 1.6;
}

@media (max-width: 800px) {
  .reflection-grid {
    grid-template-columns: 1fr;
  }

  .month-title {
    font-size: 1.6rem;
  }
}
</style>