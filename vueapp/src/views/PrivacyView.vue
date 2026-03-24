<template>
  <main class="info-page">
    <section class="info-content">
      <h1>Privacy Policy</h1>
      <p class="subtitle">
        This privacy policy explains what we collect, how we use it, and the choices you have.
      </p>

      <div class="info-section">
        <h2>What we collect</h2>
        <ul class="info-list">
          <li><strong>Account information:</strong> if you sign in with Google, we may store your Google ID, name, and email.</li>
          <li><strong>App data:</strong> study plans, sessions, reflections, and preferences you choose to save.</li>
          <li><strong>Basic analytics (optional):</strong> performance and usage data to help improve the app.</li>
        </ul>
      </div>

      <div class="info-section">
        <h2>How we use your data</h2>
        <ul class="info-list">
          <li>To create and manage your account and study sessions.</li>
          <li>To improve features, fix bugs, and keep the app reliable.</li>
          <li>To keep your experience consistent across devices when supported.</li>
        </ul>
      </div>

      <div class="info-section">
        <h2>What we do not do</h2>
        <ul class="info-list">
          <li>We do not sell your personal information.</li>
          <li>We do not show your private study content to other users.</li>
        </ul>
      </div>

      <div class="info-section">
        <h2>Security</h2>
        <p>
          We take reasonable steps to protect your data. No system is completely secure, so we recommend using a secure Google account and protecting your device.
        </p>
      </div>

      <div class="info-section">
        <h2>Your choices</h2>
        <ul class="info-list">
          <li>You can request deletion of your data when backend support is enabled.</li>
          <li>You can contact us at any time with privacy-related questions.</li>
        </ul>
      </div>

      <div class="info-section">
        <h2>Contact</h2>
        <p>
          Questions or concerns? Reach out through the
          <RouterLink to="/contact">Contact Us</RouterLink>
          page.
        </p>
      </div>

      <p class="small-note">
        Last updated: {{ new Date().toLocaleDateString() }}
      </p>

      <div class="actions">
        <RouterLink to="/welcome" class="btn-outline">Back to Home</RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.info-page {
  min-height: calc(100vh - 140px);
  width: min(1100px, calc(100% - 32px));
  margin: 0 auto;
  padding: 48px 20px 60px;
  color: white;
}

.info-content {
  max-width: 900px;
  margin: 0 auto;
  text-align: center;
}

.info-content h1 {
  font-size: 56px;
  font-weight: 900;
  margin-bottom: 10px;
  letter-spacing: -0.02em;
  color: #ffffff;
}

.subtitle {
  margin-bottom: 34px;
  opacity: 0.9;
  font-size: 20px;
  color: rgba(255, 255, 255, 0.88);
}

.info-section {
  margin-bottom: 28px;
  text-align: left;
}

.info-section h2 {
  margin: 0 0 10px;
  font-size: 24px;
  font-weight: 900;
  color: #ffffff;
}

.info-section p {
  margin: 0;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.7;
}

.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.info-list li {
  padding: 14px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.7;
}

.info-list strong {
  color: #ffffff;
}

.info-content a {
  color: #ffffff;
  font-weight: 800;
  text-decoration: underline;
}

.small-note {
  margin-top: 10px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 13px;
  font-weight: 600;
  text-align: left;
}

.actions {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

.btn-outline {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 20px;
  border-radius: 999px;
  font-weight: 800;
  text-decoration: none;
  border: 2px solid white;
  color: white;
  background: transparent;
  transition: 0.2s ease;
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.15);
}

@media (max-width: 700px) {
  .info-content h1 {
    font-size: 42px;
  }

  .subtitle {
    font-size: 18px;
  }

  .info-section h2 {
    font-size: 20px;
  }
}
</style>