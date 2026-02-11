<template>
  <main class="page">
    <section class="card hero">
      <h1>StudyFlow</h1>
      <p>Structure your study. Stay in control.</p>

      <div class="buttons">
        <RouterLink to="/dashboard" class="btn btn--primary">Get Started</RouterLink>
        <button class="btn btn--secondary" type="button">Log In</button>
      </div>

      <ul class="bullets">
        <li>Build sessions using approved study activities</li>
        <li>Get suggestions without losing control</li>
        <li>Edit your plan before starting focus mode</li>
      </ul>
    </section>
  </main>
</template>

<style scoped>
.hero h1 {
  margin: 0 0 6px;
  font-size: 34px;
}

.hero p {
  margin: 0 0 16px;
  color: #374151;
}

.buttons {
  display: flex;
  gap: 12px;
  margin: 14px 0 18px;
  flex-wrap: wrap;
}

.btn {
  padding: 10px 14px;
  border-radius: 10px;
  font-weight: 700;
  border: 1px solid transparent;
  cursor: pointer;
}

.btn--primary {
  background: var(--nav-blue);
  color: var(--text-white);
}

.btn--primary:hover {
  background: var(--nav-blue-hover);
}

.btn--secondary {
  background: white;
  border-color: #d1d5db;
  color: #111827;
}

.btn--secondary:hover {
  background: #f9fafb;
}

.bullets {
  margin: 0;
  padding-left: 18px;
  color: #374151;
}
</style>