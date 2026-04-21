<script setup lang="ts">
import { ref, computed } from "vue";
import { useRouter } from "vue-router";

// This file handles the reflection page where users can rate their focus and
// energy levels, note what worked well, record what they will change next time,
// and save these reflections to improve future session suggestions.

const router = useRouter();

const focusRating = ref(3);
const energyLevel = ref("Medium");
const workedWell = ref("");
const improveNext = ref("");
const notes = ref("");

const focusLabel = computed(() => {
  switch (focusRating.value) {
    case 1:
      return "Very distracted";
    case 2:
      return "Struggled to focus";
    case 3:
      return "Average focus";
    case 4:
      return "Good focus";
    case 5:
      return "Fully focused";
    default:
      return "";
  }
});

function getStoredUserId(): number | null {
  const raw = localStorage.getItem("studybuddy_user");
  if (!raw) return null;

  const user = JSON.parse(raw);
  return user.userId ?? null;
}

async function saveReflection() {
  const userId = getStoredUserId();

  if (!userId) {
    alert("No logged-in user found.");
    return;
  }

  try {
    const res = await fetch("http://localhost:8080/api/reflections", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        userId,
        focusRating: focusRating.value,
        energyLevel: energyLevel.value,
        workedWell: workedWell.value,
        improveNext: improveNext.value,
        notes: notes.value,
      }),
    });

    if (!res.ok) {
      throw new Error("Failed to save reflection.");
    }

    alert("Reflection saved successfully.");
  } catch (error) {
    console.error(error);
    alert("Could not save reflection.");
  }
}
</script>

<template>
  <main class="page reflection-page">
    <div class="reflection-header">
      <h1 class="page-title">Reflection</h1>
      <p class="page-subtitle">
        Take a moment to reflect on your session. This helps improve future suggestions.
      </p>
    </div>

    <section class="reflection-card">
      <h2 class="card-title">How did your session go?</h2>

      <div class="field">
        <label>
          How focused were you during this session?
          <span
            class="info-icon"
            title="1 = very distracted, 5 = fully focused"
            aria-label="Focus rating guide"
          >
            ⓘ
          </span>
        </label>

        <div class="range-row">
          <input
            v-model="focusRating"
            type="range"
            min="1"
            max="5"
            aria-label="Focus rating from 1 to 5"
          />
          <span class="pill">{{ focusRating }}</span>
        </div>

        <p class="scale-live">{{ focusLabel }}</p>

        <div class="scale">
          <span>1 – Very distracted</span>
          <span>3 – Average</span>
          <span>5 – Fully focused</span>
        </div>
      </div>

      <div class="field">
        <label for="energy-level">Energy level</label>
        <select id="energy-level" v-model="energyLevel" class="input">
          <option>Low</option>
          <option>Medium</option>
          <option>High</option>
        </select>
      </div>

      <div class="field">
        <label for="worked-well">What worked well?</label>
        <textarea
          id="worked-well"
          v-model="workedWell"
          class="textarea"
          rows="3"
          placeholder="For example: starting with practice questions helped me settle into the session"
        ></textarea>
      </div>

      <div class="field">
        <label for="improve-next">What will you change next time?</label>
        <textarea
          id="improve-next"
          v-model="improveNext"
          class="textarea"
          rows="3"
          placeholder="For example: shorter blocks and more breaks"
        ></textarea>
      </div>

      <div class="field">
        <label for="notes">Notes (optional)</label>
        <textarea
          id="notes"
          v-model="notes"
          class="textarea"
          rows="4"
          placeholder="Anything else you want to remember"
        ></textarea>
      </div>

      <div class="actions">
        <button
          class="btn-ghost"
          type="button"
          @click="router.push('/reflection/history')"
        >
          View History
        </button>
        <button
          class="btn-ghost"
          type="button"
          @click="router.push('/dashboard')"
        >
          Cancel
        </button>
        <button class="btn-primary" type="button" @click="saveReflection">
          Save Reflection
        </button>
      </div>
    </section>
  </main>
</template>

<style scoped>
.reflection-page {
  min-height: calc(100vh - 140px);
  padding-top: 24px;
  padding-bottom: 40px;
  color: #ffffff;
}

.reflection-header {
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
  max-width: 42rem;
}

.reflection-card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 18px;
  padding: 24px;
}

.card-title {
  margin: 0 0 16px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.field {
  margin-bottom: 16px;
}

label {
  display: block;
  font-weight: 800;
  margin-bottom: 8px;
  color: #ffffff;
  line-height: 1.4;
}

.input,
.textarea {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(0, 0, 0, 0.12);
  color: #ffffff;
  outline: none;
}

.input::placeholder,
.textarea::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.input:focus,
.textarea:focus {
  border-color: rgba(255, 255, 255, 0.35);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.06);
}

.range-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.range-row input[type="range"] {
  width: 100%;
}

.pill {
  background: rgba(255, 255, 255, 0.14);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.18);
  padding: 6px 10px;
  border-radius: 999px;
  font-weight: 900;
  min-width: 40px;
  text-align: center;
}

.scale {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.75);
}

.scale-live {
  margin-top: 6px;
  font-size: 13px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.9);
}

.info-icon {
  margin-left: 6px;
  cursor: help;
  font-size: 14px;
  opacity: 0.8;
}

.info-icon:hover {
  opacity: 1;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 18px;
}

.btn-primary,
.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 18px;
  border-radius: 999px;
  font-weight: 900;
  cursor: pointer;
  transition:
    background 0.15s ease,
    transform 0.15s ease,
    border-color 0.15s ease;
}

.btn-primary {
  background: #ffffff;
  color: #0b3a8a;
  border: none;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}
</style>