<template>
  <main class="page plan-details-page">
    <div class="plan-header">
      <h1 class="page-title">Plan Details</h1>
      <p class="page-subtitle">Edit your plan before starting focus mode.</p>
    </div>

    <div class="layout">
      <!-- Plan info -->
      <section class="plan-card">
        <h2 class="card-title">Plan Info</h2>

        <div class="field">
          <label>Plan name</label>
          <input class="input" type="text" value="COMP2230 Revision" />
        </div>

        <div class="field">
          <label>Total duration (minutes)</label>
          <input class="input" type="number" value="60" />
        </div>

        <div class="actions">
          <button class="btn-ghost" type="button">Save Changes</button>
          <RouterLink class="btn-primary" to="/sessions/1/edit">
            Open in Editor
          </RouterLink>
        </div>
      </section>

      <!-- Blocks -->
      <section class="plan-card">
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
.plan-details-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.plan-header {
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

/* layout */

.layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

@media (min-width: 960px) {
  .layout {
    grid-template-columns: 1.2fr 1fr;
  }
}

/* glass card */

.plan-card {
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

/* fields */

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

/* blocks */

.blocks {
  list-style: none;
  padding: 0;
  margin: 0;
}

.block {
  padding: 14px;
  border-radius: 14px;
  margin-bottom: 10px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  font-weight: 800;
}

/* buttons */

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