<template>
  <main class="page">
    <h1 class="page-title">New Session</h1>
    <p class="page-subtitle">Choose a goal and generate a starting structure.</p>

    <section class="card">
      <h2 class="card-title">Session setup</h2>

      <div class="grid">
        <div class="field">
          <label>Duration (minutes)</label>
          <input class="input" type="number" value="60" />
        </div>

        <div class="field">
          <label>Energy level</label>
          <select class="input">
            <option>Low</option>
            <option selected>Medium</option>
            <option>High</option>
          </select>
        </div>

        <div class="field grid-span">
          <label>Goal / output</label>
          <input class="input" type="text" value="Exam prep" />
        </div>
      </div>

      <div class="actions">
        <RouterLink class="btn btn--primary" to="/suggestions">Use AI suggestions</RouterLink>
        <RouterLink class="btn btn--ghost" to="/sessions/1/edit">Create manually</RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.page-title { margin: 0 0 6px; color: #fff; }
.page-subtitle { margin: 0 0 18px; color: rgba(255,255,255,.85); }

.card-title { margin: 0 0 12px; color: #0b3b86; }

.grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

@media (min-width: 900px) {
  .grid { grid-template-columns: 1fr 1fr; }
  .grid-span { grid-column: span 2; }
}

.field label { display: block; font-weight: 700; margin-bottom: 6px; color: #0b3b86; }

.input {
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(0,0,0,.12);
}

.actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 14px; }
.btn { padding: 10px 14px; border-radius: 10px; font-weight: 800; }
.btn--primary { background: #0b3b86; color: #fff; }
.btn--ghost { background: rgba(11,59,134,.1); color: #0b3b86; }
</style>