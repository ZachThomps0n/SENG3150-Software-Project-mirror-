<template>
  <main class="page">
    <h1>Dashboard</h1>

    <div class="grid">
      <section class="card">
        <h2>Start a new session</h2>
        <p>Create a structured study session using approved activities.</p>
        <button class="btn" type="button">New Session</button>
      </section>

      <section class="card">
        <h2>Saved plans</h2>
        <ul class="list">
          <li class="list__item">COMP2230 Revision (60 mins)</li>
          <li class="list__item">Assignment Prep (90 mins)</li>
          <li class="list__item">Exam Practice (45 mins)</li>
        </ul>
      </section>

      <section class="card">
        <h2>Today</h2>
        <p><strong>Sessions completed:</strong> 0</p>
        <p><strong>Focus time:</strong> 0 mins</p>
      </section>
    </div>
  </main>
</template>

<style scoped>
h1 { margin: 0 0 14px; }

.grid {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 14px;
}

.card {
  grid-column: span 12;
}

@media (min-width: 900px) {
  .card:nth-child(1) { grid-column: span 6; }
  .card:nth-child(2) { grid-column: span 6; }
  .card:nth-child(3) { grid-column: span 12; }
}

h2 {
  margin: 0 0 8px;
}

p { margin: 0 0 12px; color: #374151; }

.btn {
  background: var(--nav-blue);
  color: var(--text-white);
  border: none;
  border-radius: 10px;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
}

.btn:hover { background: var(--nav-blue-hover); }

.list {
  margin: 0;
  padding-left: 18px;
  color: #374151;
}

.list__item { margin: 6px 0; }
</style>