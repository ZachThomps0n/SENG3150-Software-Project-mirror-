<script setup lang="ts">
import TopNav from "./components/TopNav.vue";
import AppFooter from "./components/AppFooter.vue";
import { onMounted } from "vue";
import { useStore } from "./store/store";

const store = useStore();

onMounted(() => {
  store.fetchDashConfig();
  store.fetchUserFiles();
});
</script>

<template>
  <div class="app-layout">
    <TopNav />

    <main class="app-content">
      <router-view />
    </main>

    <AppFooter />
  </div>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-content {
  flex: 1;
}
</style>
