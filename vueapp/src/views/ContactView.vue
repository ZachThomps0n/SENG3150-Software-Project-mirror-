<script setup lang="ts">
import { ref } from "vue";

const firstName = ref("");
const lastName = ref("");
const email = ref("");
const subject = ref("General enquiry");
const message = ref("");

const submitted = ref(false);

function submitContact() {
  submitted.value = true;
}
</script>

<template>
  <main class="page contact-page">
    <header class="contact-header">
      <h1 class="page-title">Contact</h1>
      <p class="page-subtitle">
        Need help or have a question? Send us a message and we will get back to you.
      </p>
    </header>

    <section class="contact-card">
      <div v-if="submitted" class="success">
        <h2 class="success-title">Message Sent</h2>
        <p class="success-text">
          Thanks — we have received your message. We will reply to
          <strong>{{ email }}</strong> if provided.
        </p>

        <button class="btn-ghost" type="button" @click="submitted = false">
          Send Another
        </button>
      </div>

      <form v-else class="form" @submit.prevent="submitContact">
        <div class="form-row">
          <div class="field">
            <label for="firstName">First name</label>
            <input
              id="firstName"
              v-model="firstName"
              class="input"
              type="text"
              placeholder="eg. Ryan"
              required
            />
          </div>

          <div class="field">
            <label for="lastName">Last name</label>
            <input
              id="lastName"
              v-model="lastName"
              class="input"
              type="text"
              placeholder="eg. Gosling"
              required
            />
          </div>
        </div>

        <div class="form-row">
          <div class="field">
            <label for="email">Email</label>
            <input
              id="email"
              v-model="email"
              class="input"
              type="email"
              placeholder="eg. name@email.com"
              required
            />
          </div>

          <div class="field">
            <label for="subject">Subject</label>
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
          <label for="message">Message</label>
          <textarea
            id="message"
            v-model="message"
            class="input textarea"
            rows="7"
            placeholder="Write your message here..."
            required
          />
        </div>

        <div class="actions">
          <button class="btn-primary" type="submit">Send Message</button>
          <p class="hint">We will respond within 1-2 business days.</p>
        </div>
      </form>
    </section>
  </main>
</template>

<style scoped>
.contact-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.contact-header {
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

.contact-card {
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
  min-height: 160px;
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

.hint {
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

.success-text strong {
  color: #ffffff;
}
</style>