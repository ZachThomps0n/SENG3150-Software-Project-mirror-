<template>
  <main class="page summary-page">
    <div class="summary-header">
      <h1 class="page-title">Session Summary</h1>
      <p class="page-subtitle">A quick recap of your focus session.</p>
    </div>

    <section class="summary-card">
      <h2 class="card-title">Results</h2>

      <div class="stats">
        <div class="stat">
          <div class="stat-label">Total time</div>
          <div class="stat-value">60 min</div>
        </div>

        <div class="stat">
          <div class="stat-label">Blocks completed</div>
          <div class="stat-value">4</div>
        </div>

        <div class="stat">
          <div class="stat-label">Breaks taken</div>
          <div class="stat-value">3</div>
        </div>
      </div>

      <div class="actions">
        <RouterLink class="btn-primary" to="/dashboard">
          Back to Dashboard
        </RouterLink>

        <RouterLink class="btn-ghost" to="/plans">
          Save as Plan
        </RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.summary-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.summary-header {
  margin-bottom: 20px;
}

.page-title {
  margin: 0 0 8px;
  color: #ffffff;
  font-size: 44px;
  font-weight: 900;
  letter-spacing: -0.02em;
}

.page-subtitle {
  margin: 0;
  color: rgba(255, 255, 255, 0.86);
  font-size: 16px;
}

.summary-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.card-title {
  margin: 0 0 16px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.stats {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

@media (min-width: 900px) {
  .stats {
    grid-template-columns: repeat(3, 1fr);
  }
}

.stat {
  padding: 16px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.stat-label {
  font-weight: 700;
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
}

.stat-value {
  font-size: 28px;
  font-weight: 900;
  color: #ffffff;
  margin-top: 6px;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 20px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  text-decoration: none;
  background: #ffffff;
  color: #0b3a8a;
  transition: background 0.15s ease, transform 0.15s ease;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  text-decoration: none;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: background 0.15s ease, transform 0.15s ease;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}
</style>