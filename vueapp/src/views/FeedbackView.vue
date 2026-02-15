<script setup lang="ts">
import { ref } from "vue";

const name = ref("");
const email = ref("");
const category = ref("General");
const rating = ref(5);
const message = ref("");

const submitted = ref(false);

function submitFeedback() {
  // For now: just simulating submit (later POST to backend)
  submitted.value = true;

  // name.value = "";
  // email.value = "";
  // category.value = "General";
  // rating.value = 5;
  // message.value = "";
}
</script>

<template>
  <main class="page feedback">
    <header class="feedback__header">
      <h1 class="feedback__title">Feedback</h1>
      <p class="feedback__subtitle">
        Help us improve StudyBuddy. Your feedback is anonymous unless you include
        your details.
      </p>
    </header>

    <section class="card feedback__card">
      <div v-if="submitted" class="success">
        <h2 class="success__title">Thanks!</h2>
        <p class="success__text">
          Your feedback has been recorded. We really appreciate it.
        </p>
        <button class="btn btn--secondary" type="button" @click="submitted = false">
          Submit another
        </button>
      </div>

      <form v-else class="form" @submit.prevent="submitFeedback">
        <div class="form__row">
          <div class="field">
            <label class="label" for="name">Name (optional)</label>
            <input id="name" v-model="name" class="input" type="text" placeholder="Seng3150" />
          </div>

          <div class="field">
            <label class="label" for="email">Email (optional)</label>
            <input
              id="email"
              v-model="email"
              class="input"
              type="email"
              placeholder="name@email.com"
            />
          </div>
        </div>

        <div class="form__row">
          <div class="field">
            <label class="label" for="category">Category</label>
            <select id="category" v-model="category" class="input">
              <option>General</option>
              <option>Bug / Issue</option>
              <option>Feature Request</option>
              <option>UI / Design</option>
              <option>Performance</option>
            </select>
          </div>

          <div class="field">
            <label class="label" for="rating">Rating</label>
            <div class="rating">
              <input
                id="rating"
                v-model.number="rating"
                class="input"
                type="number"
                min="1"
                max="5"
              />
              <span class="rating__hint">1 = poor, 5 = excellent</span>
            </div>
          </div>
        </div>

        <div class="field">
          <label class="label" for="message">Message</label>
          <textarea
            id="message"
            v-model="message"
            class="input textarea"
            rows="6"
            placeholder="Tell us what worked, what did not, and what you would love to see next…"
            required
          />
        </div>

        <div class="actions">
          <button class="btn btn--primary" type="submit">Send feedback</button>
          <p class="privacy">
            We will only use this to improve the app (no spam).
          </p>
        </div>
      </form>
    </section>
  </main>
</template>

<style scoped>
/* Page background to match dashboard */
.feedback {
  min-height: calc(100vh - 140px);
  padding: 40px 18px 70px;
  background: linear-gradient(180deg, #0b3a8a 0%, #0a57c9 55%, #0a63e0 100%);
  color: #ffffff;
}

.feedback__header {
  max-width: 1100px;
  margin: 0 auto 18px;
}

.feedback__title {
  margin: 0 0 6px;
  font-size: 42px;
  letter-spacing: -0.02em;
}

.feedback__subtitle {
  margin: 0;
  opacity: 0.9;
}

/* Card look */
.feedback__card {
  max-width: 1100px;
  margin: 0 auto;
  padding: 26px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(10px);
}

/* Form layout */
.form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form__row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

@media (max-width: 900px) {
  .form__row {
    grid-template-columns: 1fr;
  }
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.label {
  font-weight: 700;
  opacity: 0.95;
}

.input {
  border-radius: 12px;
  padding: 12px 12px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  background: rgba(10, 20, 45, 0.25);
  color: #ffffff;
  outline: none;
}

.input::placeholder {
  color: rgba(255, 255, 255, 0.65);
}

.input:focus {
  border-color: rgba(255, 255, 255, 0.45);
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.12);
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

.rating__hint {
  font-size: 13px;
  opacity: 0.85;
}

/* Actions */
.actions {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  margin-top: 6px;
}

.btn {
  border-radius: 12px;
  padding: 10px 14px;
  font-weight: 800;
  border: 1px solid transparent;
  cursor: pointer;
}

.btn--primary {
  background: #ffffff;
  color: #0b3a8a;
}

.btn--primary:hover {
  background: rgba(255, 255, 255, 0.92);
}

.btn--secondary {
  background: transparent;
  color: #ffffff;
  border-color: rgba(255, 255, 255, 0.35);
}

.btn--secondary:hover {
  background: rgba(255, 255, 255, 0.10);
}

.privacy {
  margin: 0;
  font-size: 13px;
  opacity: 0.85;
}

/* Success state */
.success__title {
  margin: 0 0 6px;
}

.success__text {
  margin: 0 0 14px;
  opacity: 0.9;
}
</style>