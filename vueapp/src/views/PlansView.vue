<template>
  <main class="page">
    <h1 class="page-title">Plans</h1>
    <p class="page-subtitle">Saved plans you can reuse and edit anytime.</p>

    <section class="card">
      <div class="row">
        <h2 class="card-title">Saved plans</h2>
        <RouterLink class="btn btn--primary" to="/sessions/new">New plan</RouterLink>
      </div>

      <ul class="list">
        <li class="list-item">
          <RouterLink class="link" to="/plans/1">COMP2230 Revision (60 mins)</RouterLink>
          <span class="muted">Last used: Today</span>
        </li>
        <li class="list-item">
          <RouterLink class="link" to="/plans/2">Assignment Prep (90 mins)</RouterLink>
          <span class="muted">Last used: Yesterday</span>
        </li>
        <li class="list-item">
          <RouterLink class="link" to="/plans/3">Exam Practice (45 mins)</RouterLink>
          <span class="muted">Last used: 3 days ago</span>
        </li>
      </ul>
    </section>
  </main>
</template>

<style scoped>
.page-title { margin: 0 0 6px; color: #fff; }
.page-subtitle { margin: 0 0 18px; color: rgba(255,255,255,.85); }

.card-title { margin: 0; }

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.list { list-style: none; padding: 0; margin: 0; }
.list-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(255,255,255,.08);
  margin-bottom: 10px;
}

.link { color: #fff; font-weight: 700; }
.muted { color: rgba(255,255,255,.75); font-size: 14px; }

.btn { padding: 10px 14px; border-radius: 10px; font-weight: 800; }
.btn--primary { background: #ffffff; color: #0b3b86; }
</style>