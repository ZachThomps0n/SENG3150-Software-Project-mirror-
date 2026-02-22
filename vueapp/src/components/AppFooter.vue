<script setup lang="ts">
</script>

<template>
  <footer class="app-footer">
    <div class="footer__inner">
      <div class="footer__copy">
        © {{ new Date().getFullYear() }} StudyBuddy · Study Smart
      </div>

      <div class="footer__links">
        <!-- Using RouterLink for internal pages -->
        <RouterLink to="/feedback">Feedback</RouterLink>
        <RouterLink to="/terms">Terms and Conditions</RouterLink>
        <RouterLink to="/contact">Contact Us</RouterLink>
        <RouterLink to="/about">About Us</RouterLink>
        <RouterLink to="/privacy">Privacy Policy</RouterLink>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.app-footer {
  background: #ffffff;
  border-top: 1px solid rgba(15, 23, 42, 0.10);
}

.footer__inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 14px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.footer__copy {
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
}

.footer__links {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}

.footer__links a {
  color: #64748b;
  text-decoration: none;
  font-size: 14px;
  font-weight: 600;
  padding: 6px 8px;
  border-radius: 10px;
  transition: background 0.15s ease, color 0.15s ease;
}

.footer__links a:hover {
  color: #1d4ed8;
  background: rgba(29, 78, 216, 0.08);
}

/* makes active footer links look consistent */
.footer__links a.router-link-active {
  color: #1d4ed8;
}
</style>