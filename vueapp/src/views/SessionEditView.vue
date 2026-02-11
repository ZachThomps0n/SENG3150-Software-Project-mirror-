<template>
  <main class="page">
    <h1 class="page-title">Edit Session</h1>
    <p class="page-subtitle">You can reorder and edit blocks before starting focus mode.</p>

    <div class="layout">
      <section class="card">
        <h2 class="card-title">Session blocks</h2>

        <ul class="blocks">
          <li class="block">
            <div class="block-title">Warm-up</div>
            <div class="block-meta">5 min</div>
          </li>
          <li class="block">
            <div class="block-title">Practice questions</div>
            <div class="block-meta">25 min</div>
          </li>
          <li class="block">
            <div class="block-title">Review mistakes</div>
            <div class="block-meta">15 min</div>
          </li>
          <li class="block">
            <div class="block-title">Summary notes</div>
            <div class="block-meta">15 min</div>
          </li>
        </ul>

        <div class="actions">
          <button class="btn btn--ghost" type="button">Save plan</button>
          <RouterLink class="btn btn--primary" to="/focus">Start focus mode</RouterLink>
        </div>
      </section>

      <section class="card">
        <h2 class="card-title">Add block</h2>

        <div class="field">
          <label>Block name</label>
          <input class="input" type="text" placeholder="e.g., Flashcards" />
        </div>

        <div class="field">
          <label>Minutes</label>
          <input class="input" type="number" placeholder="10" />
        </div>

        <button class="btn btn--primary" type="button">Add</button>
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
  .layout { grid-template-columns: 1.5fr 1fr; }
}

.card-title { margin: 0 0 12px; color: #0b3b86; }

.blocks { list-style: none; padding: 0; margin: 0; }
.block {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(11,59,134,.08);
  margin-bottom: 10px;
}
.block-title { font-weight: 800; color: #0b3b86; }
.block-meta { color: rgba(0,0,0,.65); }

.field { margin-bottom: 12px; }
label { display: block; font-weight: 700; margin-bottom: 6px; color: #0b3b86; }
.input { width: 100%; padding: 10px 12px; border-radius: 10px; border: 1px solid rgba(0,0,0,.12); }

.actions { display: flex; gap: 10px; flex-wrap: wrap; margin-top: 12px; }
.btn { padding: 10px 14px; border-radius: 10px; font-weight: 800; border: 0; cursor: pointer; }
.btn--primary { background: #0b3b86; color: #fff; }
.btn--ghost { background: rgba(11,59,134,.1); color: #0b3b86; }
</style>