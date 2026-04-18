<script setup lang="ts">
import { ref, onMounted } from "vue";

// This file handles the reflection history page where users can review their previous reflections and identify patterns in their study habits.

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

function getStoredUserId(): number | null {
  const raw = localStorage.getItem("studybuddy_user");
  if (!raw) return null;

  const user = JSON.parse(raw);
  return user.userId ?? null;
}

function formatDate(dateString: string): string {
  const date = new Date(dateString);
  return date.toLocaleDateString("en-AU", {
    year: "numeric",
    month: "long",
    day: "numeric",
  });
}

async function loadReflections() {
  const userId = getStoredUserId();

  if (!userId) {
    error.value = "No logged-in user found.";
    loading.value = false;
    return;
  }

  try {
    const res = await fetch(`http://localhost:8080/api/reflections/user/${userId}`);

    if (!res.ok) {
      throw new Error("Failed to load reflections.");
    }

    reflections.value = await res.json();
  } catch (err) {
    console.error(err);
    error.value = "Could not load reflection history.";
  } finally {
    loading.value = false;
  }
}
onMounted(loadReflections);

</script>

<template>
  <main class="page history-page">
    <div class="history-header">
      <h1 class="page-title">Reflection History</h1>
      <p class="page-subtitle">
        Review your previous reflections and identify patterns in your study habits.
      </p>
    </div>

        <div v-if="loading" class="history-card">
      <p>Loading reflections...</p>
    </div>

    <div v-else-if="error" class="history-card">
      <p>{{ error }}</p>
    </div>

    <div v-else-if="reflections.length === 0" class="history-card">
      <p>No reflections saved yet.</p>
    </div>

    <section v-else class="history-list">
      <article
        v-for="item in reflections"
        :key="item.reflectionId"
        class="history-card"
      >
        <div class="history-top">
          <h2>{{ formatDate(item.createdAt) }}</h2>
          <span class="pill">Focus {{ item.focusRating }}/5</span>
        </div>

        <p><strong>Energy:</strong> {{ item.energyLevel }}</p>
        <p><strong>What worked well:</strong> {{ item.workedWell || "Not provided" }}</p>
        <p><strong>What to improve:</strong> {{ item.improveNext || "Not provided" }}</p>
        <p><strong>Notes:</strong> {{ item.notes || "None" }}</p>
      </article>
    </section>
  </main>
</template>

<style scoped>
.history-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.history-header {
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

.history-list {
  display: grid;
  gap: 16px;
}

.history-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 22px;
}

.history-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.history-top h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 900;
  color: #ffffff;
}

.history-card p {
  margin: 8px 0;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;
}

.history-card strong {
  color: #ffffff;
}

.pill {
  background: rgba(255, 255, 255, 0.14);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.18);
  padding: 6px 10px;
  border-radius: 999px;
  font-weight: 900;
}
</style>