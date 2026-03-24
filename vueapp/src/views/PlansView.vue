<template>
  <main class="page plans-page">
    <div class="plans-header">
      <h1 class="page-title">Plans</h1>
      <p class="page-subtitle">Saved plans you can reuse and edit anytime.</p>
    </div>

    <section class="plans-card">
      <div class="row">
        <h2 class="card-title">Saved Plans</h2>
        <RouterLink class="btn-primary" to="/sessions/new">New Plan</RouterLink>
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
.plans-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.plans-header {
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

.plans-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.card-title {
  margin: 0;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.list-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
  margin-bottom: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.link {
  color: #ffffff;
  font-weight: 800;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.muted {
  color: rgba(255, 255, 255, 0.76);
  font-size: 14px;
  font-weight: 600;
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
</style>