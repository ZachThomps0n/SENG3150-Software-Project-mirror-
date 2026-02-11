<script setup lang="ts">
import { ref } from "vue";

const focusRating = ref(3);          // 1–5
const energyLevel = ref("Medium");   // Low/Medium/High
const workedWell = ref("");
const improveNext = ref("");
const notes = ref("");

function saveReflection() {
  // MVP: placeholder. Later connect to Pinia + DB.
  alert("Reflection saved (connect to DB later).");

  // Optional: clear fields
  // workedWell.value = "";
  // improveNext.value = "";
  // notes.value = "";
}
</script>

<template>
  <main class="page reflection">
    <h1 class="page-title">Reflection</h1>
    <p class="page-subtitle">
      Take 1–2 minutes to reflect. This helps improve future session suggestions.
    </p>

    <section class="card">
      <h2 class="card-title">How did your session go?</h2>

      <div class="field">
        <label>Focus quality (1–5)</label>
        <div class="range-row">
          <input type="range" min="1" max="5" v-model="focusRating" />
          <span class="pill">{{ focusRating }}</span>
        </div>
      </div>

      <div class="field">
        <label>Energy level</label>
        <select v-model="energyLevel" class="input">
          <option>Low</option>
          <option>Medium</option>
          <option>High</option>
        </select>
      </div>

      <div class="field">
        <label>What worked well?</label>
        <textarea v-model="workedWell" class="textarea" rows="3" placeholder="e.g. Practice questions first helped me focus"></textarea>
      </div>

      <div class="field">
        <label>What will you change next time?</label>
        <textarea v-model="improveNext" class="textarea" rows="3" placeholder="e.g. Shorter blocks + more breaks"></textarea>
      </div>

      <div class="field">
        <label>Notes (optional)</label>
        <textarea v-model="notes" class="textarea" rows="4" placeholder="Anything else you want to remember"></textarea>
      </div>

      <div class="actions">
        <button class="btn-ghost" type="button" @click="$router.push('/dashboard')">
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
/* Match your blue theme pages (white text) */
.reflection {
  color: #fff;
}

.page-title {
  margin: 0 0 6px;
  color: #fff;
}

.page-subtitle {
  margin: 0 0 18px;
  color: rgba(255, 255, 255, 0.85);
}

.card-title {
  margin: 0 0 14px;
  color: #0b3b86;
}

/* fields */
.field {
  margin-bottom: 14px;
}

label {
  display: block;
  font-weight: 800;
  margin-bottom: 6px;
  color: #0b3b86;
}

.input,
.textarea {
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(0, 0, 0, 0.12);
}

.range-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.range-row input[type="range"] {
  width: 100%;
}

.pill {
  background: rgba(11, 59, 134, 0.10);
  color: #0b3b86;
  border: 1px solid rgba(11, 59, 134, 0.20);
  padding: 6px 10px;
  border-radius: 999px;
  font-weight: 900;
  min-width: 40px;
  text-align: center;
}

/* actions */
.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.btn-primary {
  background: #0b3b86;
  color: #fff;
  border: none;
  padding: 10px 16px;
  border-radius: 10px;
  font-weight: 900;
  cursor: pointer;
}

.btn-primary:hover {
  opacity: 0.95;
}

.btn-ghost {
  background: rgba(11, 59, 134, 0.10);
  color: #0b3b86;
  border: none;
  padding: 10px 16px;
  border-radius: 10px;
  font-weight: 900;
  cursor: pointer;
}
</style>