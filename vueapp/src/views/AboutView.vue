<template>
  <main class="info-page">
    <section class="info-content">
      <h1>About Us</h1>
      <p class="subtitle">
        StudyBuddy helps students plan better study sessions, stay focused, and reflect on progress over time.
      </p>

      <div class="info-section">
        <h2>What we do</h2>
        <ul class="info-list">
          <li><strong>Plan smarter:</strong> build structured sessions using guided activities.</li>
          <li><strong>Stay focused:</strong> use Focus Mode to work in blocks with breaks.</li>
          <li><strong>Improve over time:</strong> track reflections and adjust your approach.</li>
        </ul>
      </div>

      <div class="info-section">
        <h2>Why we built it</h2>
        <p>
          We wanted a simple tool that supports consistency without overwhelming you.
          StudyBuddy is designed to keep things clear, fast, and student-friendly.
        </p>
      </div>

      <div class="info-section">
        <h2>Contact</h2>
        <p>
          Have feedback or want to report an issue? Use the
          <RouterLink to="/contact">Contact Us</RouterLink>
          page.
        </p>
      </div>

      <div class="actions">
        <RouterLink to="/welcome" class="btn-outline">Back to Home</RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.info-page {
  min-height: calc(100vh - 140px);
  width: min(1100px, calc(100% - 32px));
  margin: 0 auto;
  padding: 48px 20px 60px;
  color: white;
}

.info-content {
  max-width: 900px;
  margin: 0 auto;
  text-align: center;
}

.info-content h1 {
  font-size: 56px;
  font-weight: 900;
  margin-bottom: 10px;
  letter-spacing: -0.02em;
  color: #ffffff;
}

.subtitle {
  margin-bottom: 34px;
  opacity: 0.9;
  font-size: 20px;
  color: rgba(255, 255, 255, 0.88);
}

.info-section {
  margin-bottom: 28px;
  text-align: left;
}

.info-section h2 {
  margin: 0 0 10px;
  font-size: 24px;
  font-weight: 900;
  color: #ffffff;
}

.info-section p {
  margin: 0;
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.7;
}

.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.info-list li {
  padding: 14px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.7;
}

.info-list strong {
  color: #ffffff;
}

.info-content a {
  color: #ffffff;
  font-weight: 800;
  text-decoration: underline;
}

.actions {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

.btn-outline {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 20px;
  border-radius: 999px;
  font-weight: 800;
  text-decoration: none;
  border: 2px solid white;
  color: white;
  background: transparent;
  transition: 0.2s ease;
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.15);
}

@media (max-width: 700px) {
  .info-content h1 {
    font-size: 42px;
  }

  .subtitle {
    font-size: 18px;
  }

  .info-section h2 {
    font-size: 20px;
  }
}
</style>