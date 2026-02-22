<script setup lang="ts">
import { ref } from "vue";

const firstName = ref("");
const lastName = ref("");
const email = ref("");
const subject = ref("General enquiry");
const message = ref("");

const submitted = ref(false);

function submitContact() {
  // Later: POST to backend. For now: simulate success.
  submitted.value = true;
}
</script>

<template>
  <main class="page contact">
    <header class="contact__header">
      <h1 class="contact__title">Contact</h1>
      <p class="contact__subtitle">
        Need help or have a question? Send us a message and we will get back to you.
      </p>
    </header>

    <section class="card contact__card">
      <div v-if="submitted" class="success">
        <h2 class="success__title">Message sent</h2>
        <p class="success__text">
          Thanks — we have received your message. We will reply to <strong>{{ email }}</strong> if provided.
        </p>
        <button class="btn btn--secondary" type="button" @click="submitted = false">
          Send another
        </button>
      </div>

      <form v-else class="form" @submit.prevent="submitContact">
        <div class="form__row">
          <div class="field">
            <label class="label" for="firstName">First name</label>
            <input
              id="firstName"
              v-model="firstName"
              class="input"
              type="text"
              placeholder="seng3150"
              required
            />
          </div>

          <div class="field">
            <label class="label" for="lastName">Last name</label>
            <input
              id="lastName"
              v-model="lastName"
              class="input"
              type="text"
              placeholder="Matore"
              required
            />
          </div>
        </div>

        <div class="form__row">
          <div class="field">
            <label class="label" for="email">Email</label>
            <input
              id="email"
              v-model="email"
              class="input"
              type="email"
              placeholder="name@email.com"
              required
            />
          </div>

          <div class="field">
            <label class="label" for="subject">Subject</label>
            <select id="subject" v-model="subject" class="input">
              <option>General enquiry</option>
              <option>Bug / Issue</option>
              <option>Account / Login</option>
              <option>Feature request</option>
              <option>Other</option>
            </select>
          </div>
        </div>

        <div class="field">
          <label class="label" for="message">Message</label>
          <textarea
            id="message"
            v-model="message"
            class="input textarea"
            rows="7"
            placeholder="Write your message here…"
            required
          />
        </div>

        <div class="actions">
          <button class="btn btn--primary" type="submit">Send message</button>
          <p class="hint">We will respond within 1-2 business days.</p>
        </div>
      </form>
    </section>
  </main>
</template>

<style scoped>
/* Same blue dashboard style */
.contact {
  min-height: calc(100vh - 140px);
  padding: 40px 18px 70px;
  background: linear-gradient(180deg, #0b3a8a 0%, #0a57c9 55%, #0a63e0 100%);
  color: #ffffff;
}

.contact__header {
  max-width: 1100px;
  margin: 0 auto 18px;
}

.contact__title {
  margin: 0 0 6px;
  font-size: 42px;
  letter-spacing: -0.02em;
}

.contact__subtitle {
  margin: 0;
  opacity: 0.9;
}

/* Glass card */
.contact__card {
  max-width: 1100px;
  margin: 0 auto;
  padding: 26px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(10px);
}

/* Form */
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
  font-weight: 800;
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
  min-height: 160px;
}

/* Buttons */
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
  font-weight: 900;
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

.hint {
  margin: 0;
  font-size: 13px;
  opacity: 0.85;
}

/* Success */
.success__title {
  margin: 0 0 6px;
}

.success__text {
  margin: 0 0 14px;
  opacity: 0.9;
}
</style>