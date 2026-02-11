<template>
  <main class="page">
    <section class="card hero">
      <h1>StudyBuddy</h1>
      <p class="subtitle">Study Smart. Build better study sessions.</p>

      <div class="buttons">
        <RouterLink to="/dashboard" class="btn-primary">
          Get Started
        </RouterLink>

        <RouterLink to="/" class="btn-ghost">
          Log In
        </RouterLink>
      </div>

      <ul class="bullets">
        <li>Build sessions using approved study activities</li>
        <li>Get suggestions without losing control</li>
        <li>Edit your plan before starting focus mode</li>
      </ul>
    </section>
  </main>
</template>

<style scoped>
.hero {
  text-align: center;
  padding: 40px 24px;
}

.hero h1 {
  font-size: 48px;
  font-weight: 900;
  margin-bottom: 8px;
}

.subtitle {
  margin-bottom: 24px;
  opacity: 0.85;
  font-size: 18px;
}

.buttons {
  display: flex;
  justify-content: center;
  gap: 14px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.bullets {
  list-style: none;
  padding: 0;
  margin: 0 auto;
  max-width: 420px;
  text-align: left;
}

.bullets li {
  padding: 10px 0;
  border-bottom: 1px solid rgba(255,255,255,0.15);
  opacity: 0.9;
}
</style>