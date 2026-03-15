<script setup lang="ts">
const reflections = [
  {
    id: 1,
    date: "15 March 2026",
    focus: 4,
    energy: "High",
    workedWell: "Practice questions helped me stay focused.",
    improveNext: "Take a break sooner.",
    notes: "Felt more productive in the morning."
  },
  {
    id: 2,
    date: "13 March 2026",
    focus: 3,
    energy: "Medium",
    workedWell: "Revision notes were helpful.",
    improveNext: "Reduce phone distractions.",
    notes: "Need shorter sessions next time."
  }
];
</script>

<template>
  <main class="page history-page">
    <div class="history-header">
      <h1 class="page-title">Reflection History</h1>
      <p class="page-subtitle">
        Review your previous reflections and identify patterns in your study habits.
      </p>
    </div>

    <section class="history-list">
      <article v-for="item in reflections" :key="item.id" class="history-card">
        <div class="history-top">
          <h2>{{ item.date }}</h2>
          <span class="pill">Focus {{ item.focus }}/5</span>
        </div>

        <p><strong>Energy:</strong> {{ item.energy }}</p>
        <p><strong>What worked well:</strong> {{ item.workedWell }}</p>
        <p><strong>What to improve:</strong> {{ item.improveNext }}</p>
        <p><strong>Notes:</strong> {{ item.notes }}</p>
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