<script setup lang="ts">
</script>

<template>
  <main class="welcome">
    <section class="hero">
      <h1>StudyBuddy</h1>
      <p class="subtitle">
        Study Smart. Build better study sessions.
      </p>

      <div class="buttons">
        <RouterLink to="/signup" class="btn btn--primary">
          Get Started
        </RouterLink>

        <RouterLink to="/login" class="btn btn--secondary">
          Log In
        </RouterLink>
      </div>

      <ul class="bullets">
        <li>Build structured sessions with approved study activities</li>
        <li>Get AI suggestions without losing control</li>
        <li>Edit your plan before starting focus mode</li>
        <li>Track reflections and improve over time</li>
      </ul>
    </section>
  </main>
</template>

<style scoped>
.welcome {
  min-height: calc(100vh - 140px);
  padding: 60px 20px;
  background: linear-gradient(
    180deg,
    #0b3a8a 0%,
    #0a57c9 55%,
    #0a63e0 100%
  );
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
}

.hero {
  text-align: center;
  max-width: 600px;
}

.hero h1 {
  font-size: 56px;
  font-weight: 900;
  margin-bottom: 10px;
  letter-spacing: -0.02em;
}

.subtitle {
  margin-bottom: 28px;
  opacity: 0.9;
  font-size: 20px;
}

.buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

/* Buttons */
.btn {
  padding: 12px 20px;
  border-radius: 999px;
  font-weight: 800;
  text-decoration: none;
  transition: 0.2s ease;
}

.btn--primary {
  background: white;
  color: #0b3a8a;
}

.btn--primary:hover {
  background: rgba(255, 255, 255, 0.9);
}

.btn--secondary {
  background: transparent;
  border: 2px solid white;
  color: white;
}

.btn--secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

.bullets {
  list-style: none;
  padding: 0;
  margin: 0 auto;
  max-width: 450px;
  text-align: left;
}

.bullets li {
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  opacity: 0.9;
}
</style>