<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from "vue";

const open = ref(false);

function toggle() {
  open.value = !open.value;
}

function close() {
  open.value = false;
}

function onDocClick(e: MouseEvent) {
  const target = e.target as HTMLElement;
  // close if clicking outside the component
  if (!target.closest(".profile-menu")) close();
}

function onKey(e: KeyboardEvent) {
  if (e.key === "Escape") close();
}

onMounted(() => {
  document.addEventListener("click", onDocClick);
  document.addEventListener("keydown", onKey);
});
onBeforeUnmount(() => {
  document.removeEventListener("click", onDocClick);
  document.removeEventListener("keydown", onKey);
});
</script>

<template>
  <div class="profile-menu">
    <!-- Button stays the same vibe as your current Profile button -->
    <button class="profile-btn" type="button" @click.stop="toggle" :aria-expanded="open">
      Profile
      <span class="chev" :class="{ up: open }">▾</span>
    </button>

    <div v-if="open" class="menu" role="menu">
      <RouterLink class="item" to="/profile" role="menuitem" @click="close">Profile</RouterLink>
      <RouterLink class="item" to="/settings" role="menuitem" @click="close">Settings</RouterLink>

      <div class="sep"></div>

      <RouterLink class="item" to="/help" role="menuitem" @click="close">Help</RouterLink>
      <RouterLink class="item" to="/faqs" role="menuitem" @click="close">FAQs</RouterLink>
    </div>
  </div>
</template>

<style scoped>
.profile-menu {
  position: relative;
  display: inline-flex;
  align-items: center;
}

/* Matches your top-right pill button style */
.profile-btn {
  border: none;
  cursor: pointer;
  padding: 8px 14px;
  border-radius: 12px;
  font-weight: 800;
  color: #ffffff;
  background: linear-gradient(180deg, #1d4ed8, #1e40af);
  box-shadow: 0 6px 16px rgba(0,0,0,0.14);
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.profile-btn:hover {
  filter: brightness(1.03);
}

.chev {
  font-size: 12px;
  opacity: 0.9;
  transform: translateY(1px);
  transition: transform 0.15s ease;
}

.chev.up {
  transform: rotate(180deg) translateY(-1px);
}

/* Dropdown */
.menu {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  width: 220px;
  background: #ffffff;
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 14px;
  box-shadow: 0 18px 50px rgba(0,0,0,0.18);
  padding: 8px;
  z-index: 50;
}

.item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 10px;
  border-radius: 12px;
  text-decoration: none;
  color: #0f172a;
  font-weight: 700;
  font-size: 14px;
}

.item:hover {
  background: rgba(29, 78, 216, 0.08);
  color: #1d4ed8;
}

.sep {
  height: 1px;
  background: rgba(15, 23, 42, 0.10);
  margin: 6px 6px;
}
</style>