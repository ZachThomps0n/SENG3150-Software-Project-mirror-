<template>
  <main class="page edit-session-page">
    <div class="edit-session-header">
      <h1 class="page-title">Edit Session</h1>
      <p class="page-subtitle">
        You can reorder and edit blocks before starting focus mode.
      </p>
    </div>

    <div class="layout">
      <section class="edit-card">
        <h2 class="card-title">Session Blocks</h2>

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
          <button class="btn-ghost" type="button">Save Plan</button>
          <RouterLink class="btn-primary" to="/focus">Start Focus Mode</RouterLink>
        </div>
      </section>

      <section class="edit-card">
        <h2 class="card-title">Add Block</h2>

        <div class="field">
          <label>Block name</label>
          <input class="input" type="text" placeholder="e.g. Flashcards" />
        </div>

        <div class="field">
          <label>Minutes</label>
          <input class="input" type="number" placeholder="10" />
        </div>

        <button class="btn-primary" type="button">Add</button>
      </section>
    </div>
  </main>
</template>

<style scoped>
.edit-session-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.edit-session-header {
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

.layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

@media (min-width: 960px) {
  .layout {
    grid-template-columns: 1.5fr 1fr;
  }
}

.edit-card {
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

.blocks {
  list-style: none;
  padding: 0;
  margin: 0;
}

.block {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  margin-bottom: 10px;
}

.block-title {
  font-weight: 900;
  color: #ffffff;
}

.block-meta {
  color: rgba(255, 255, 255, 0.82);
  font-weight: 700;
}

.field {
  margin-bottom: 14px;
}

label {
  display: block;
  font-weight: 800;
  margin-bottom: 8px;
  color: #ffffff;
}

.input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(0, 0, 0, 0.12);
  color: #ffffff;
  outline: none;
}

.input::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.input:focus {
  border-color: rgba(255, 255, 255, 0.35);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.06);
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 16px;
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
  border: none;
  cursor: pointer;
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
  cursor: pointer;
  transition: background 0.15s ease, transform 0.15s ease;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}
</style>