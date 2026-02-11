<template>
  <header class="topnav">
    <div class="topnav__inner">
      <RouterLink to="/" class="brand">
        <span class="brand__icon">■</span>
        <span class="brand__name">StudyFlow</span>
      </RouterLink>

      <nav class="links" aria-label="Primary">
        <RouterLink to="/" class="link" active-class="link--active">Welcome</RouterLink>
        <RouterLink to="/dashboard" class="link" active-class="link--active">Dashboard</RouterLink>
        <!-- Add more routes later:
        <RouterLink to="/session" class="link" active-class="link--active">New Session</RouterLink>
        -->
      </nav>

      <div class="actions">
        <!-- optional placeholder buttons -->
        <button class="navbtn" type="button">Log In</button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.topnav {
  background: var(--nav-blue);
  color: var(--text-white);
  position: sticky;
  top: 0;
  z-index: 50;
}

.topnav__inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-weight: 700;
  color: var(--text-white);
}

.brand__icon {
  font-size: 18px;
  line-height: 1;
}

.links {
  display: flex;
  gap: 8px;
  margin-left: 12px;
}

.link {
  display: inline-block;
  padding: 8px 12px;
  border-radius: 10px;
  color: var(--text-white);
  font-weight: 600;
  transition: background 0.15s ease-in-out;
}

.link:hover {
  background: var(--nav-blue-hover);
}

.link--active {
  background: rgba(255, 255, 255, 0.18);
}

.actions {
  margin-left: auto;
}

.navbtn {
  background: rgba(255, 255, 255, 0.18);
  color: var(--text-white);
  border: 1px solid rgba(255, 255, 255, 0.35);
  padding: 8px 12px;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.15s ease-in-out;
}

.navbtn:hover {
  background: rgba(255, 255, 255, 0.28);
}
</style>