<template>
  <main class="page info">
    <section class="card info-card">
      <header class="header">
        <h1>About StudyBuddy</h1>
        <p class="sub">
          StudyBuddy helps students plan better study sessions, stay focused, and reflect on progress over time.
        </p>
      </header>

      <div class="content">
        <h2>What we do</h2>
        <ul>
          <li><strong>Plan smarter:</strong> build structured sessions using guided activities.</li>
          <li><strong>Stay focused:</strong> use Focus Mode to work in blocks with breaks.</li>
          <li><strong>Improve over time:</strong> track reflections and adjust your approach.</li>
        </ul>

        <h2>Why we built it</h2>
        <p>
          We wanted a simple tool that supports consistency without overwhelming you.
          StudyBuddy is designed to keep things clear, fast, and student-friendly.
        </p>

        <h2>Contact</h2>
        <p>
          Have feedback or want to report an issue? Use the
          <RouterLink to="/contact">Contact Us</RouterLink> page.
        </p>
      </div>

      <div class="actions">
        <RouterLink to="/welcome" class="btn">Back to Home</RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.info {
  display: grid;
  place-items: center;
  padding: 34px 18px;
}

.info-card {
  width: min(960px, 94vw);
  padding: 28px 26px;
}

.header h1 {
  margin: 0 0 8px;
  font-size: 34px;
  font-weight: 900;
}

.sub {
  margin: 0;
  color: rgba(255,255,255,0.85);
  line-height: 1.5;
  max-width: 70ch;
}

.content {
  margin-top: 18px;
  line-height: 1.6;
  color: rgba(255,255,255,0.92);
}

.content h2 {
  margin: 18px 0 8px;
  font-size: 18px;
  font-weight: 900;
}

.content ul {
  margin: 8px 0 0;
  padding-left: 18px;
}

.content a {
  color: #ffffff;
  font-weight: 900;
  text-decoration: underline;
}

.actions {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 14px;
  border-radius: 999px;
  text-decoration: none;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.18);
  color: white;
  font-weight: 900;
}

.btn:hover {
  background: rgba(255,255,255,0.18);
}

@media (max-width: 700px) {
  .info-card { padding: 22px 18px; }
  .header h1 { font-size: 28px; }
}
</style>