<template>
  <main class="page">
    <h1 class="page-title">Session Summary</h1>
    <p class="page-subtitle">A quick recap of your focus session.</p>

    <section class="card">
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
        <RouterLink class="btn btn--primary" to="/dashboard">Back to dashboard</RouterLink>
        <RouterLink class="btn btn--ghost" to="/plans">Save as plan</RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.page-title { margin: 0 0 6px; color: #fff; }
.page-subtitle { margin: 0 0 18px; color: rgba(255,255,255,.85); }

.card-title { margin: 0 0 12px; color: #0b3b86; }

.stats {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}
@media (min-width: 900px) {
  .stats { grid-template-columns: repeat(3, 1fr); }
}

.stat {
  padding: 12px;
  border-radius: 12px;
  background: rgba(11,59,134,.08);
}
.stat-label { font-weight: 700; color: rgba(0,0,0,.65); }
.stat-value { font-size: 22px; font-weight: 900; color: #0b3b86; margin-top: 4px; }

.actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 14px; }
.btn { padding: 10px 14px; border-radius: 10px; font-weight: 800; }
.btn--primary { background: #0b3b86; color: #fff; }
.btn--ghost { background: rgba(11,59,134,.1); color: #0b3b86; }
</style>