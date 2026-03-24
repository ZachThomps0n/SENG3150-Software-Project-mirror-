<template>
  <main class="info-page">
    <section class="info-content">
      <h1>Terms and Conditions</h1>
      <p class="subtitle">
        Please read these terms carefully before using StudyBuddy.
      </p>

      <p class="updated">Last updated: 2026</p>

      <div class="info-section">
        <h2>1. Introduction</h2>
        <p>
          Welcome to StudyBuddy. These Terms and Conditions govern the use of
          the StudyBuddy web application. By accessing or using the platform,
          users agree to comply with these terms. If you do not agree with these
          terms, you should discontinue use of the application.
        </p>
      </div>

      <div class="info-section">
        <h2>2. Purpose of StudyBuddy</h2>
        <p>
          StudyBuddy is designed to support students with study planning,
          productivity, and academic organisation. The platform allows users to
          create structured study sessions, manage study plans, track learning
          progress, and reflect on study activities.
        </p>
      </div>

      <div class="info-section">
        <h2>3. User Accounts</h2>
        <p>
          Users may sign in using approved authentication methods such as
          Google login. Users are responsible for maintaining the
          confidentiality of their account and for any activity that occurs
          under their account.
        </p>
      </div>

      <div class="info-section">
        <h2>4. Acceptable Use</h2>
        <p>
          Users agree to use StudyBuddy responsibly and ethically. The platform
          must not be used for unlawful, abusive, or harmful activities,
          including attempts to access other users’ data or disrupt the system.
        </p>
      </div>

      <div class="info-section">
        <h2>5. AI Assistance</h2>
        <p>
          StudyBuddy may provide AI-assisted study suggestions to help students
          organise sessions, understand concepts, or generate practice
          questions. AI responses are provided for guidance only and may not
          always be accurate. Users remain responsible for verifying
          information and ensuring compliance with academic integrity policies.
        </p>
      </div>

      <div class="info-section">
        <h2>6. User Data</h2>
        <p>
          StudyBuddy may store user-created study plans, reflections, and other
          learning materials to provide its features. Users retain ownership of
          the content they create or upload to the platform.
        </p>
      </div>

      <div class="info-section">
        <h2>7. Service Availability</h2>
        <p>
          StudyBuddy is provided as part of a software engineering project and
          may experience maintenance, updates, or temporary interruptions. The
          developers do not guarantee uninterrupted service.
        </p>
      </div>

      <div class="info-section">
        <h2>8. Limitation of Liability</h2>
        <p>
          StudyBuddy is an educational support tool. The developers are not
          responsible for academic outcomes or decisions made based on
          suggestions provided by the application.
        </p>
      </div>

      <div class="info-section">
        <h2>9. Changes to Terms</h2>
        <p>
          These Terms and Conditions may be updated from time to time.
          Continued use of StudyBuddy after updates indicates acceptance of the
          revised terms.
        </p>
      </div>

      <div class="info-section">
        <h2>10. Contact</h2>
        <p>
          For questions or feedback regarding these terms, users may contact
          the StudyBuddy development team through the application's contact or
          feedback page.
        </p>
      </div>

      <div class="actions">
        <RouterLink to="/welcome" class="btn-outline">
          Back to Home
        </RouterLink>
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
  margin-bottom: 20px;
  opacity: 0.9;
  font-size: 20px;
  color: rgba(255,255,255,0.88);
}

.updated {
  margin-bottom: 30px;
  font-size: 14px;
  opacity: 0.8;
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
  line-height: 1.7;
  color: rgba(255,255,255,0.92);
}

.actions {
  margin-top: 30px;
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
}

.btn-outline:hover {
  background: rgba(255,255,255,0.15);
}

@media (max-width:700px) {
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