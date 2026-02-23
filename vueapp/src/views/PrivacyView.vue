<template>
  <main class="page info">
    <section class="card info-card">
      <header class="header">
        <h1>Privacy Policy</h1>
        <p class="sub">
          This privacy policy explains what we collect, how we use it, and the choices you have.
        </p>
      </header>

      <div class="content">
        <h2>What we collect</h2>
        <ul>
          <li><strong>Account info:</strong> if you sign in with Google, we may store your Google ID, name, and email.</li>
          <li><strong>App data:</strong> study plans, sessions, reflections, and preferences you choose to save.</li>
          <li><strong>Basic analytics (optional):</strong> performance and usage data to improve the app.</li>
        </ul>

        <h2>How we use your data</h2>
        <ul>
          <li>To create and manage your account and sessions.</li>
          <li>To improve features, fix bugs, and keep the app reliable.</li>
          <li>To keep your experience consistent across devices (when supported).</li>
        </ul>

        <h2>What we do not do</h2>
        <ul>
          <li>We do not sell your personal information.</li>
          <li>We do not show your private study content to other users.</li>
        </ul>

        <h2>Security</h2>
        <p>
          We take reasonable steps to protect your data. No system is 100% secure, so we recommend using a secure Google
          account and keeping your device protected.
        </p>

        <h2>Your choices</h2>
        <ul>
          <li>You can request deletion of your data (when backend support is enabled).</li>
          <li>You can contact us with privacy questions anytime.</li>
        </ul>

        <h2>Contact</h2>
        <p>
          Questions or concerns? Reach out via
          <RouterLink to="/contact">Contact Us</RouterLink>.
        </p>

        <p class="small-note">
          Last updated: {{ new Date().toLocaleDateString() }}
        </p>
      </div>

      <div class="actions">
        <RouterLink to="/welcome" class="btn">Back to Home</RouterLink>
      </div>
    </section>
  </main>
</template>

<style scoped>
.info {
  display: grid;
  place-items: center;
  padding: 34px 18px;
}

.info-card {
  width: min(960px, 94vw);
  padding: 28px 26px;
}

.header h1 {
  margin: 0 0 8px;
  font-size: 34px;
  font-weight: 900;
}

.sub {
  margin: 0;
  color: rgba(255,255,255,0.85);
  line-height: 1.5;
  max-width: 70ch;
}

.content {
  margin-top: 18px;
  line-height: 1.6;
  color: rgba(255,255,255,0.92);
}

.content h2 {
  margin: 18px 0 8px;
  font-size: 18px;
  font-weight: 900;
}

.content ul {
  margin: 8px 0 0;
  padding-left: 18px;
}

.content a {
  color: #ffffff;
  font-weight: 900;
  text-decoration: underline;
}

.small-note {
  margin-top: 16px;
  color: rgba(255,255,255,0.75);
  font-size: 13px;
  font-weight: 600;
}

.actions {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 14px;
  border-radius: 999px;
  text-decoration: none;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.18);
  color: white;
  font-weight: 900;
}

.btn:hover {
  background: rgba(255,255,255,0.18);
}

@media (max-width: 700px) {
  .info-card { padding: 22px 18px; }
  .header h1 { font-size: 28px; }
}
</style>