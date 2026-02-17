<template>
  <main class="page">
    <h1 class="page-title">Plan Details</h1>
    <p class="page-subtitle">Edit your plan before starting focus mode.</p>

    <div class="layout">
      <section class="card">
        <h2 class="card-title">Plan info</h2>

        <div class="field">
          <label>Plan name</label>
          <input class="input" type="text" value="COMP2230 Revision" />
        </div>

        <div class="field">
          <label>Total duration (minutes)</label>
          <input class="input" type="number" value="60" />
        </div>

        <div class="actions">
          <button class="btn btn--ghost" type="button">Save changes</button>
          <RouterLink class="btn btn--primary" to="/sessions/1/edit">Open in editor</RouterLink>
        </div>
      </section>

      <section class="card">
        <h2 class="card-title">Blocks</h2>

        <ul class="blocks">
          <li class="block">Warm-up (5m)</li>
          <li class="block">Practice questions (25m)</li>
          <li class="block">Review mistakes (15m)</li>
          <li class="block">Summary notes (15m)</li>
        </ul>
      </section>
    </div>
  </main>
</template>

<style scoped>
.page-title { margin: 0 0 6px; color: #fff; }
.page-subtitle { margin: 0 0 18px; color: rgba(255,255,255,.85); }

.layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

@media (min-width: 960px) {
  .layout { grid-template-columns: 1.2fr 1fr; }
}

.card-title { margin: 0 0 12px; color: #0b3b86; }

.field { margin-bottom: 12px; }
label { display: block; font-weight: 700; margin-bottom: 6px; color: #0b3b86; }

.input {
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(0,0,0,.12);
  outline: none;
}

.actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 10px; }
.btn { padding: 10px 14px; border-radius: 10px; font-weight: 800; border: 0; cursor: pointer; }
.btn--primary { background: #0b3b86; color: #fff; }
.btn--ghost { background: rgba(11,59,134,.1); color: #0b3b86; }
.blocks { margin: 0; padding-left: 18px; }
.block { margin: 8px 0; }
</style>