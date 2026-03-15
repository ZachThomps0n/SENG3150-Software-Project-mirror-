<script setup>
import { ref } from "vue"

const message = ref("")

function useful() {
  message.value = "Thanks for the feedback! We're glad it helped."
}

function notUseful() {
  alert("Sorry this didn't help. Please visit the Contact page so we can assist you.")
}
</script>

<template>
  <main class="help-home">
    <section class="help-hero">
      <h1>Help</h1>
      <p class="help-subtitle">
        Quick guidance for using StudyBuddy.
      </p>

      <ul class="help-bullets">
        <li>
          <strong>Create a Study Session</strong><br />
          Start from the Home page and click <em>Get Started</em> to create your first study session.
        </li>

        <li>
          <strong>Use Focus Mode</strong><br />
          Focus Mode helps you work in timed blocks with short breaks to improve concentration.
        </li>

        <li>
          <strong>Review your Progress</strong><br />
          Use the Reflection page to record what worked well during your study sessions.
        </li>

        <li>
          <strong>Plan Ahead</strong><br />
          The dashboard calendar lets you schedule sessions in advance and keep your study organised.
        </li>
      </ul>

      <div class="help-feedback">
        <p>Was this helpful?</p>

        <div class="buttons">
          <button @click="useful" class="btn-primary">Yes</button>
          <button @click="notUseful" class="btn-ghost">No</button>
        </div>

        <p v-if="message" class="feedback-message">
          {{ message }}
        </p>
      </div>

    </section>
  </main>
</template>

<style scoped>

.help-home {
  min-height: calc(100vh - 140px);
  padding: 60px 20px;
  display: flex;
  justify-content: center;
  color: white;
}

.help-hero {
  text-align: center;
  max-width: 820px;
  width: 100%;
}

.help-hero h1 {
  font-size: 56px;
  font-weight: 900;
  margin-bottom: 10px;
}

.help-subtitle {
  margin-bottom: 34px;
  font-size: 20px;
  opacity: 0.9;
}

.help-bullets {
  list-style: none;
  padding: 0;
  margin: 0 auto;
  max-width: 720px;
  text-align: left;
}

.help-bullets li {
  padding: 16px 0;
  border-bottom: 1px solid rgba(255,255,255,0.25);
  line-height: 1.7;
}

.help-bullets strong {
  font-size: 20px;
}

.help-feedback {
  margin-top: 40px;
}

.buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 12px;
}

.feedback-message {
  margin-top: 14px;
  opacity: 0.9;
}

</style>