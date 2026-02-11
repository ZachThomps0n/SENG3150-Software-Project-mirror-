<template>
  <header class="app-header">
    <div class="nav-container">
      <!-- Left: logo/brand -->
      <RouterLink to="/welcome" class="brand">
        <div class="brand-mark">S</div>
        <div class="brand-text">
          <div class="brand-name">StudyBuddy</div>
          <div class="brand-tag">Study smart</div>
        </div>
      </RouterLink>

      <!-- Right: nav links -->
      <nav class="nav-links" aria-label="Main navigation">
        <RouterLink to="/welcome" class="nav-link">Home</RouterLink>
        <RouterLink to="/dashboard" class="nav-link">Dashboard</RouterLink>
        <RouterLink to="/focus" class="nav-link">Focus Mode</RouterLink>
      </nav>

      <!-- Far right: login button -->
      <RouterLink to="/" class="nav-cta">Log In</RouterLink>
    </div>
  </header>
</template>

<script setup lang="ts"></script>