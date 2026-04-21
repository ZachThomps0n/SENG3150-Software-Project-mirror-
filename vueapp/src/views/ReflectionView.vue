<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter, useRoute } from "vue-router";

const router = useRouter();
const route = useRoute();

const focusRating = ref(3);
const energyLevel = ref("Medium");
const workedWell = ref("");
const improveNext = ref("");
const notes = ref("");

const saving = ref(false);
const success = ref<string | null>(null);
const error = ref<string | null>(null);

const sessionId = route.query.sessionId ? Number(route.query.sessionId) : null;

function getStoredUserId(): number | null {
  const raw = localStorage.getItem("studybuddy_user");
  if (!raw) return null;

  try {
    const user = JSON.parse(raw);
    return user.userId ?? null;
  } catch {
    return null;
  }
}

function getFocusLabel(value: number): string {
  switch (value) {
    case 1:
      return "Very distracted";
    case 2:
      return "Mostly distracted";
    case 3:
      return "Moderately focused";
    case 4:
      return "Focused";
    case 5:
      return "Highly focused";
    default:
      return "";
  }
}

const focusDescription = computed(() => getFocusLabel(focusRating.value));

async function saveReflection() {
  const userId = getStoredUserId();

  if (!userId) {
    error.value = "No logged-in user found.";
    return;
  }

  try {
    saving.value = true;
    error.value = null;
    success.value = null;

    const res = await fetch("http://localhost:8080/api/reflections", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        userId,
        sessionId,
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

    success.value = "Reflection saved successfully.";

    setTimeout(() => {
      router.push("/dashboard");
    }, 1200);
  } catch (err) {
    console.error(err);
    error.value = "Could not save reflection.";
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <main class="page reflection-page">
    <div class="page-header">
      <h1 class="page-title">Reflection</h1>
      <p class="page-subtitle">
        Take a moment to reflect on your session. This helps improve future recommendations.
      </p>
    </div>

    <section class="reflection-card">
      <h2 class="card-title">How did your session go?</h2>

      <div class="field">
        <label for="focusRange">Focus quality (1–5)</label>

        <div class="focus-box">
          <div class="range-row">
            <input
              id="focusRange"
              v-model="focusRating"
              class="focus-range"
              type="range"
              min="1"
              max="5"
              step="1"
              aria-describedby="focusHelp focusScale"
            />

            <span class="pill">{{ focusRating }}</span>
          </div>


          <div id="focusScale" class="focus-scale" aria-hidden="true">
            <span>1 = Very distracted</span>
            <span>2 = Mostly distracted</span>
            <span>3 = Moderate</span>
            <span>4 = Focused</span>
            <span>5 = Highly focused</span>
          </div>
        </div>
      </div>

      <div class="field">
        <label for="energy">Energy level</label>
        <select id="energy" v-model="energyLevel" class="input">
          <option>Low</option>
          <option>Medium</option>
          <option>High</option>
        </select>
      </div>

      <div class="field">
        <label for="workedWell">What worked well?</label>
        <textarea
          id="workedWell"
          v-model="workedWell"
          class="textarea"
          rows="4"
          placeholder="e.g. Starting with practice questions helped me focus"
        />
      </div>

      <div class="field">
        <label for="improveNext">What will you change next time?</label>
        <textarea
          id="improveNext"
          v-model="improveNext"
          class="textarea"
          rows="4"
          placeholder="e.g. Use shorter focus blocks"
        />
      </div>

      <div class="field">
        <label for="notes">Additional notes (optional)</label>
        <textarea
          id="notes"
          v-model="notes"
          class="textarea"
          rows="4"
          placeholder="Anything else you want to remember"
        />
      </div>

      <div v-if="error" class="error" role="alert">
        {{ error }}
      </div>

      <div v-if="success" class="success" role="status">
        {{ success }}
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

        <button
          class="btn-primary"
          type="button"
          :disabled="saving"
          @click="saveReflection"
        >
          {{ saving ? "Saving..." : "Save Reflection" }}
        </button>
      </div>
    </section>
  </main>
</template>

<style scoped>
.reflection-page {
  color: var(--white);
}

/* Card */
.reflection-card {
  background: var(--glass);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  padding: 24px;
}

/* FIELD SPACING (MAIN FIX) */
.field {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 24px;
}

.field label {
  font-size: 15px;
  font-weight: 800;
  color: var(--white);
}

/* Inputs */
.textarea,
.input,
select {
  margin-top: 4px;
}

/* Focus section */
.focus-box {
  margin-top: 6px;
  padding: 14px;
  border-radius: var(--radius-md);
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.range-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.focus-range {
  width: 100%;
}

/* Number pill */
.pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 42px;
  min-height: 36px;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: var(--white);
  font-weight: 900;
}

/* Focus scale (key) */
.focus-scale {
  margin-top: 10px;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
}

.focus-scale span {
  padding: 10px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-muted-on-blue);
  font-size: 0.8rem;
  line-height: 1.4;
  text-align: center;
}

/* Messages */
.success {
  margin-top: 12px;
  color: #bbf7d0;
  font-weight: 700;
}

.error {
  margin-top: 12px;
  color: #fca5a5;
  font-weight: 700;
}

/* Buttons */
.actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 24px;
}

/* Responsive */
@media (max-width: 800px) {
  .focus-scale {
    grid-template-columns: 1fr;
  }
}
</style>