<template>
  <main class="faq-home">
    <section class="faq-hero">
      <h1>Frequently Asked Questions</h1>
      <p class="faq-subtitle">
        Common questions about using StudyBuddy.
      </p>

      <ul class="faq-bullets">
        <li>
          <strong>Do I need to create an account?</strong><br />
          No. StudyBuddy uses Google Sign-In for authentication.
        </li>

        <li>
          <strong>Is my Google account information stored?</strong><br />
          StudyBuddy only stores basic account details such as your name and email address.
        </li>

        <li>
          <strong>What does StudyBuddy do?</strong><br />
          It helps students plan study sessions, stay focused, and reflect on progress over time.
        </li>

        <li>
          <strong>What is a study session?</strong><br />
          A study session is a structured period of focused learning with optional breaks.
        </li>

        <li>
          <strong>What is Focus Mode?</strong><br />
          Focus Mode helps you concentrate using timed study blocks and short breaks.
        </li>

        <li>
          <strong>Can I edit or delete a study session?</strong><br />
          Yes. Sessions can be updated or removed through the session pages.
        </li>

        <li>
          <strong>What are AI suggestions?</strong><br />
          AI suggestions help generate a starting study structure based on your time, energy, and goal.
        </li>

        <li>
          <strong>Does the AI complete work for me?</strong><br />
          No. It supports planning and learning only, not dishonest assignment completion.
        </li>

        <li>
          <strong>Can I track my study progress?</strong><br />
          Yes. StudyBuddy supports reflections and progress tracking over time.
        </li>

        <li>
          <strong>Where is my data stored?</strong><br />
          Your data will be stored securely once backend database integration is enabled.
        </li>
      </ul>
    </section>
  </main>
</template>

<style scoped>
.faq-home {
  min-height: calc(100vh - 140px);
  padding: 60px 20px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  color: white;
}

.faq-hero {
  text-align: center;
  max-width: 820px;
  width: 100%;
}

.faq-hero h1 {
  font-size: 56px;
  font-weight: 900;
  margin-bottom: 10px;
  letter-spacing: -0.02em;
  color: #ffffff;
}

.faq-subtitle {
  margin-bottom: 34px;
  opacity: 0.9;
  font-size: 20px;
  color: rgba(255, 255, 255, 0.88);
}

.faq-bullets {
  list-style: none;
  padding: 0;
  margin: 0 auto;
  max-width: 760px;
  text-align: left;
}

.faq-bullets li {
  padding: 16px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.7;
}

.faq-bullets strong {
  display: inline-block;
  margin-bottom: 4px;
  color: #ffffff;
  font-size: 20px;
  font-weight: 800;
}
</style>