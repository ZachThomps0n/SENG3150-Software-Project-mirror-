<script setup lang="ts">

// This file handles the list of study sessions on the dashboard. 

type SessionListItem = {
  id: number;
  title: string;
  subtitle?: string;
};

defineProps<{
  title: string;
  items: SessionListItem[];
}>();
</script>

<template>
  <section class="list-card">
    <h2 class="card-title">{{ title }}</h2>

    <div v-if="items.length === 0" class="empty-state">
      No items yet.
    </div>

    <ul v-else class="session-list">
      <li v-for="item in items" :key="item.id" class="session-item">
        <div class="session-title">{{ item.title }}</div>
        <div v-if="item.subtitle" class="session-subtitle">
          {{ item.subtitle }}
        </div>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.list-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
  color: #ffffff;
}

.card-title {
  margin: 0 0 16px;
  font-size: 24px;
  font-weight: 900;
}

.session-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 12px;
}

.session-item {
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.session-title {
  font-weight: 900;
}

.session-subtitle {
  margin-top: 4px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.empty-state {
  color: rgba(255, 255, 255, 0.8);
}
</style>