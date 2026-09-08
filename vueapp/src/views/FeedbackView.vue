<script setup lang="ts">
import { ref } from "vue";

const name = ref("");
const email = ref("");
const category = ref("General");
const rating = ref(5);
const message = ref("");

const submitted = ref(false);

function submitFeedback() {
  submitted.value = true;
}
</script>

<template>
  <main class="page feedback-page">
    <header class="feedback-header">
      <h1 class="page-title">Feedback</h1>
      <p class="page-subtitle">
        Help us improve StudyBuddy. Your feedback is anonymous unless you include
        your details.
      </p>
    </header>

    <section class="feedback-card">
      <div v-if="submitted" class="success">
        <h2 class="success-title">Thanks!</h2>
        <p class="success-text">
          Your feedback has been recorded. We really appreciate it.
        </p>
        <button class="btn-ghost" type="button" @click="submitted = false">
          Submit Another
        </button>
      </div>

      <form v-else class="form" @submit.prevent="submitFeedback">
        <div class="form-row">
          <div class="field">
            <label for="name">Name (optional)</label>
            <input
              id="name"
              v-model="name"
              class="input"
              type="text"
              placeholder="eg. Keyshia"
            />
          </div>

          <div class="field">
            <label for="email">Email (optional)</label>
            <input
              id="email"
              v-model="email"
              class="input"
              type="email"
              placeholder="eg. name@email.com"
            />
          </div>
        </div>

        <div class="form-row">
          <div class="field">
            <label for="category">Category</label>
            <select id="category" v-model="category" class="input">
              <option>General</option>
              <option>Bug / Issue</option>
              <option>Feature Request</option>
              <option>UI / Design</option>
              <option>Performance</option>
            </select>
          </div>

          <div class="field">
            <label for="rating">Rating</label>
            <div class="rating">
              <input
                id="rating"
                v-model.number="rating"
                class="input"
                type="number"
                min="1"
                max="5"
              />
              <span class="rating-hint">1 = poor, 5 = excellent</span>
            </div>
          </div>
        </div>

        <div class="field">
          <label for="message">Message</label>
          <textarea
            id="message"
            v-model="message"
            class="input textarea"
            rows="6"
            placeholder="Tell us what worked, what did not, and what you would love to see next..."
            required
          />
        </div>

        <div class="actions">
          <button class="btn-primary" type="submit">Send Feedback</button>
          <p class="privacy">
            We will only use this to improve the app.
          </p>
          
        </div>
      </form>
    </section>
  </main>
</template>

<style scoped>
.feedback-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.feedback-header {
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

.feedback-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

@media (max-width: 900px) {
  .form-row {
    grid-template-columns: 1fr;
  }
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field label {
  font-weight: 800;
  color: #ffffff;
}

.input {
  border-radius: 12px;
  padding: 12px 14px;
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

select.input option {
  color: #0f172a;
}

.textarea {
  resize: vertical;
  min-height: 140px;
}

.rating {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rating-hint {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
}

.actions {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  margin-top: 6px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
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

.privacy {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
}

.success-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 900;
  color: #ffffff;
}

.success-text {
  margin: 0 0 16px;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;
}
</style>