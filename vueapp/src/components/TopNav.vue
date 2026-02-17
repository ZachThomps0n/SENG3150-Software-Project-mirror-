<template>
  <header class="topnav">
    <div class="topnav__inner">
      <!-- Logo Left -->
      <RouterLink to="/welcome" class="brand">
        <span class="brand__mark">S</span>
        <span class="brand__name">StudyBuddy</span>
      </RouterLink>

      <!-- Tabs Right -->
      <nav class="tabs" aria-label="Main navigation">
        <RouterLink to="/welcome" class="tab">Home</RouterLink>
        <RouterLink to="/dashboard" class="tab">Dashboard</RouterLink>
        <RouterLink to="/suggestions" class="tab">AI</RouterLink>
        <RouterLink to="/focus" class="tab">Focus Mode</RouterLink>
        <RouterLink to="/plans" class="tab">Plans</RouterLink>
        <RouterLink to="/sessions/new" class="tab">New Session</RouterLink>
        <RouterLink to="/reflection" class="tab">Reflection</RouterLink>
      </nav>

      <!-- Login button far right -->
      <RouterLink to="/" class="loginBtn">Log In</RouterLink>
    </div>
  </header>
</template>

<style scoped lang="scss">
.topnav {
  background: #ffffff;
  border-bottom: 1px solid rgba(15, 23, 42, 0.10);
  position: sticky;
  top: 0;
  z-index: 100;
}

.topnav__inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 14px 18px;
  display: flex;
  align-items: center;
  gap: 18px;
}

/* Brand */
.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}

.brand__mark {
  width: 34px;
  height: 34px;
  border-radius: 999px;
  display: grid;
  place-items: center;
  font-weight: 900;
  color: #ffffff;
  background: #1d4ed8;
}

.brand__name {
  font-weight: 800;
  color: #051741;
  letter-spacing: 0.2px;
}

/* Tabs right */
.tabs {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 22px;
}

.tab {
  color: #475569;
  font-weight: 600;
  text-decoration: none;
  padding: 10px 4px;
  position: relative;
  transition: color 0.15s ease;
}

.tab:hover {
  color: #1d4ed8;
}

/* Vue Router adds this class automatically to active links */
.tab.router-link-active {
  color: #1d4ed8;
}

/* underline for active tab */
.tab.router-link-active::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: -6px;
  width: 100%;
  height: 2px;
  background: #1d4ed8;
}

/* Login button */
.loginBtn {
  margin-left: 14px;
  padding: 10px 14px;
  border-radius: 10px;
  background: #1d4ed8;
  color: #ffffff;
  font-weight: 800;
  text-decoration: none;
  transition: background 0.15s ease;
}

.loginBtn:hover {
  background: #1e40af;
}
</style>