<script setup lang="ts">
import { computed, ref } from "vue";
import { useStore } from "../store/store";
import axios from "axios";

type Energy = "Low" | "Medium" | "High";

type ActivityKey =
  | "Read/skim notes"
  | "Summarise notes"
  | "Flashcards"
  | "Review mistakes"
  | "Practice questions"
  | "Watch lecture/video"
  | "Assignment tasks"
  | "Break/reset";

type PlanItem = { activity: ActivityKey; duration: number; notes?: string };

type AiMode =
  | "Explain a topic"
  | "Quiz me"
  | "Help me revise"
  | "Give me hints"
  | "Reflect with me"
  | "Summarise notes";

const duration = ref(60);
const energy = ref<Energy>("Medium");
const goal = ref("Exam prep");

const suggestion = ref<PlanItem[]>([]);
const generated = ref<Boolean>(false);
const loading = ref<Boolean>(false);

const store = useStore();

const totalMinutes = computed(() => {
  if (suggestion.value == null || suggestion.value == undefined) return 0;
  console.log("triggered");
  var totalTime = 0;
  suggestion.value.forEach((activity: PlanItem) => {
    totalTime += activity.duration;
  });

  return totalTime;
  // suggestion.value.reduce((sum, i) => sum + i.minutes, 0),
});

function clamp(n: number, min: number, max: number) {
  return Math.max(min, Math.min(max, n));
}

function buildSuggestion(): PlanItem[] {
  const d = clamp(Number(duration.value) || 60, 10, 180);
  const isExam = goal.value.toLowerCase().includes("exam");
  const isAssign = goal.value.toLowerCase().includes("assign");

  const blocks: PlanItem[] = [];

//   // Always start with a short "setup" (mentally reduces friction)
//   blocks.push({
//     activity: "Read/skim notes",
//     minutes: energy.value === "Low" ? 8 : 6,
//   });

//   if (energy.value === "Low") {
//     blocks.push({ activity: "Flashcards", minutes: 10 });
//     blocks.push({ activity: "Break/reset", minutes: 5 });
//     blocks.push({ activity: "Summarise notes", minutes: 12 });
//     blocks.push({ activity: "Break/reset", minutes: 5 });
//     blocks.push({
//       activity: isAssign ? "Assignment tasks" : "Practice questions",
//       minutes: 15,
//     });
//   } else if (energy.value === "Medium") {
//     blocks.push({
//       activity: isExam ? "Practice questions" : "Summarise notes",
//       minutes: 18,
//     });
//     blocks.push({ activity: "Review mistakes", minutes: 10 });
//     blocks.push({ activity: "Break/reset", minutes: 5 });
//     blocks.push({ activity: "Flashcards", minutes: 12 });
//     blocks.push({
//       activity: isAssign ? "Assignment tasks" : "Practice questions",
//       minutes: 15,
//     });
//   } else {
//     // High energy = deeper work + more practice
//     blocks.push({ activity: "Practice questions", minutes: 22 });
//     blocks.push({ activity: "Review mistakes", minutes: 12 });
//     blocks.push({ activity: "Break/reset", minutes: 5 });
//     blocks.push({
//       activity: isAssign ? "Assignment tasks" : "Practice questions",
//       minutes: 20,
//     });
//     blocks.push({ activity: "Summarise notes", minutes: 10 });
//   }

//   // Adjust total to match duration (add/remove from the last work block)
//   const currentTotal = blocks.reduce((s, b) => s + b.minutes, 0);
//   const diff = d - currentTotal;

//   if (diff !== 0) {
//     // Find the last non-break block to adjust
//     for (let i = blocks.length - 1; i >= 0; i--) {
//       if (blocks[i].activity !== "Break/reset") {
//         blocks[i].minutes = clamp(blocks[i].minutes + diff, 5, 120);
//         break;
//       }
//     }
//   }

//   // Add quick notes (helps explainability)
//   return blocks.map((b) => ({
//     ...b,
//     note:
//       b.activity === "Practice questions"
//         ? "Aim for accuracy over speed."
//         : b.activity === "Review mistakes"
//           ? "Write 1–2 key fixes per mistake."
//           : b.activity === "Break/reset"
//             ? "Stand up + water."
//             : undefined,
//   }));
// }

async function aiBuildSuggestion() {
  //Map with actual values
  const parameters = {
    courseId: 2,
    userId: 1,
    duration: duration.value,
    energy: energy.value,
    goal: goal.value, //Add some data validation for SQL Injection, etc.
  };

  const response = await axios.post(
    store.server + "/generate-session-suggestion",
    parameters,
    // {
    //   params: parameters,
    // },
  );
  console.log(response.data.sessionItems);
  suggestion.value = response.data.sessionItems;
  generated.value = true;
  loading.value = false;
}

function generate() {
  loading.value = true;

  //TEMP Stud reduce token use

  suggestion.value = [
    {
      activity: "Read/skim notes",
      duration: 15,
      notes: "Go through the security and sorting algorithms summaries.",
    },
    {
      activity: "Summarise notes",
      duration: 10,
      notes: "Condense key points from the wireless attacks and IDPS sections.",
    },
    {
      activity: "Practice questions",
      duration: 15,
      notes:
        "Attempt questions related to sorting algorithm complexities and attack detection.",
    },
    {
      activity: "Flashcards",
      duration: 10,
      notes:
        "Review flashcards for encryption protocols and sorting algorithm types.",
    },
    {
      activity: "Break/reset",
      duration: 10,
      notes: "Take a quick break and refresh for the next session.",
    },
  ];
  // aiBuildSuggestion();

  generated.value = true;
  loading.value = false;

  // suggestion.value = buildSuggestion();
}

function applyToDraft() {
  alert("Applied to draft plan.");
}

/* Floating AI Chat */
const aiOpen = ref(false);
const aiMode = ref<AiMode>("Explain a topic");
const aiInput = ref("");

const aiMessages = ref<{ role: "assistant" | "user"; text: string }[]>([
  {
    role: "assistant",
    text: "Hi, I'm Buddy! I can help with revision, planning, hints, and reflection.",
  },
]);

function toggleAi() {
  aiOpen.value = !aiOpen.value;
}

function chooseMode(mode: AiMode) {
  aiMode.value = mode;

  let text = "";
  if (mode === "Explain a topic") {
    text = "Tell me the topic and I'll explain it simply with examples.";
  } else if (mode === "Quiz me") {
    text = "Tell me the topic and I'll give you short practice questions.";
  } else if (mode === "Help me revise") {
    text = "Tell me what you're revising and I'll suggest a study approach.";
  } else if (mode === "Give me hints") {
    text = "Tell me what you're stuck on and I'll give hints, not answers.";
  } else if (mode === "Reflect with me") {
    text = "Tell me about your study session and I'll help you reflect.";
  } else if (mode === "Summarise notes") {
    text = "Paste a short idea or topic and I'll help summarise it.";
  }

  aiMessages.value.push({ role: "user", text: mode });
  aiMessages.value.push({ role: "assistant", text });
}

function sendAiPrompt() {
  if (!aiInput.value.trim()) return;

  const userText = aiInput.value.trim();
  aiMessages.value.push({ role: "user", text: userText });

  let reply = "";

  if (aiMode.value === "Explain a topic") {
    reply = `A good way to understand "${userText}" is to start with the main definition, then connect it to one example from your class or notes.`;
  } else if (aiMode.value === "Quiz me") {
    reply = `Try these self-check prompts for "${userText}": What is it? Why does it matter? Can you give one example?`;
  } else if (aiMode.value === "Help me revise") {
    reply = `For "${userText}", revise in 3 steps: read key notes, test yourself from memory, then summarise the idea in your own words.`;
  } else if (aiMode.value === "Give me hints") {
    reply = `Hint for "${userText}": break it into smaller steps, identify what you already know, and focus on the first missing link rather than the full answer.`;
  } else if (aiMode.value === "Reflect with me") {
    reply = `Think about "${userText}" like this: what worked well, what slowed you down, and what one change would improve your next study session?`;
  } else if (aiMode.value === "Summarise notes") {
    reply = `A simple summary of "${userText}" should include the key idea, 2-3 important points, and one example or application.`;
  }

  aiMessages.value.push({ role: "assistant", text: reply });
  aiInput.value = "";
}
</script>

<template>
  <main class="page suggestions">
    <header class="header">
      <h1>AI Suggestions</h1>
      <p class="sub">Generate a session structure — you can edit everything.</p>
    </header>

    <section class="card panel">
      <div class="controls">
        <label class="field">
          <span>Duration (minutes)</span>
          <input type="number" v-model="duration" min="10" max="180" />
        </label>

        <label class="field">
          <span>Energy level</span>
          <select v-model="energy">
            <option>Low</option>
            <option>Medium</option>
            <option>High</option>
          </select>
        </label>

        <label class="field grow">
          <span>Goal / output</span>
          <input
            v-model="goal"
            placeholder="e.g. Exam prep, Notes, Assignment"
          />
        </label>

        <button class="btn-primary" type="button" @click="generate">
          Generate suggestion
        </button>
        <div v-if="loading">
          <h4>This may take some, please do not change pages</h4>
        </div>
      </div>
    </section>
    <section v-if="generated" class="card panel">
      <div class="topRow">
        <h2>Suggested plan</h2>
        <div class="meta">
          Total: <strong>{{ totalMinutes }}</strong> mins
        </div>
      </div>

      <ol class="list">
        <li v-for="(item, idx) in suggestion" :key="idx" class="item">
          <div class="left">
            <div class="name">{{ item.activity }}</div>
            <div v-if="item.notes" class="note">{{ item.notes }}</div>
          </div>

          <div class="right">
            <span class="mins">{{ item.duration }}m</span>
          </div>
        </li>
      </ol>

      <div class="actions">
        <button class="btn-ghost" type="button" @click="generate">
          Regenerate
        </button>
        <button class="btn-primary" type="button" @click="applyToDraft">
          Apply to draft plan
        </button>
      </div>

      <p class="hint">
        You stay in control — apply this to your draft, then edit activities and
        times before Focus Mode.
      </p>
    </section>

    <!-- FLOATING AI BUTTON -->
    <button class="ai-launcher" @click="toggleAi" aria-label="Open AI chat">
      <span class="ai-avatar">AI</span>
      <span class="ai-plus">{{ aiOpen ? "x" : "+" }}</span>
    </button>

    <!-- FLOATING CHAT -->
    <section v-if="aiOpen" class="ai-chat-window">
      <div class="ai-chat-header">
        <div>
          <h3>Buddy</h3>
          <p>Guided study support</p>
        </div>
        <button class="close-btn" @click="toggleAi">x</button>
      </div>

      <p class="ai-rule">
        StudyBuddy AI helps with revision, planning, reflection, and hints. It
        does not complete assessed work.
      </p>

      <div class="mode-grid">
        <button class="mode-btn" @click="chooseMode('Explain a topic')">
          Explain
        </button>
        <button class="mode-btn" @click="chooseMode('Quiz me')">Quiz me</button>
        <button class="mode-btn" @click="chooseMode('Help me revise')">
          Revise
        </button>
        <button class="mode-btn" @click="chooseMode('Give me hints')">
          Hints
        </button>
        <button class="mode-btn" @click="chooseMode('Reflect with me')">
          Reflect
        </button>
        <button class="mode-btn" @click="chooseMode('Summarise notes')">
          Summarise
        </button>
      </div>

      <div class="chat-box">
        <div
          v-for="(msg, index) in aiMessages"
          :key="index"
          class="chat-msg"
          :class="msg.role"
        >
          {{ msg.text }}
        </div>
      </div>

      <div class="chat-input">
        <input
          v-model="aiInput"
          type="text"
          placeholder="Enter topic or study question..."
          @keyup.enter="sendAiPrompt"
        />
        <button class="btn-primary" @click="sendAiPrompt">Send</button>
      </div>
    </section>
  </main>
</template>

<style scoped>
.suggestions {
  color: #fff;
}

.header h1 {
  margin: 0 0 6px;
  color: #fff;
}

.sub {
  margin: 0 0 16px;
  opacity: 0.85;
}

.panel {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
  border-radius: 16px;
}

.controls {
  display: grid;
  grid-template-columns: 170px 160px 1fr auto;
  gap: 12px;
  align-items: end;
}

@media (max-width: 900px) {
  .controls {
    grid-template-columns: 1fr;
  }
}

.field {
  display: grid;
  gap: 6px;
}

.field span {
  font-size: 13px;
  font-weight: 800;
  opacity: 0.9;
}

.field input,
.field select,
.chat-input input {
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(0, 0, 0, 0.16);
  color: #fff;
  padding: 10px 12px;
  outline: none;
}

.field input::placeholder,
.chat-input input::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.grow {
  min-width: 0;
}

.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 12px;
  padding: 11px 14px;
  font-weight: 900;
  cursor: pointer;
}

.btn-primary:hover {
  background: #e5e7eb;
}

.btn-ghost,
.mode-btn,
.close-btn {
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 12px;
  padding: 11px 14px;
  cursor: pointer;
  font-weight: 800;
}

.btn-ghost:hover,
.mode-btn:hover,
.close-btn:hover {
  background: rgba(255, 255, 255, 0.28);
}

.topRow {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.meta {
  opacity: 0.9;
}

.list {
  margin: 0;
  padding-left: 18px;
  display: grid;
  gap: 10px;
}

.item {
  list-style: none;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.name {
  font-weight: 900;
}

.note {
  margin-top: 4px;
  font-size: 13px;
  opacity: 0.85;
}

.mins {
  font-weight: 900;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 14px;
  flex-wrap: wrap;
}

.hint {
  margin: 12px 0 0;
  font-size: 13px;
  opacity: 0.85;
}

/* floating launcher */
.ai-launcher {
  position: fixed;
  right: 22px;
  bottom: 22px;
  width: 68px;
  height: 68px;
  border: none;
  border-radius: 999px;
  background: linear-gradient(180deg, #1d4ed8, #1e40af);
  color: #fff;
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.28);
  cursor: pointer;
  display: grid;
  place-items: center;
  z-index: 1200;
}

.ai-avatar {
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 0.5px;
}

.ai-plus {
  position: absolute;
  right: 8px;
  bottom: 6px;
  width: 22px;
  height: 22px;
  border-radius: 999px;
  background: #fff;
  color: #1d4ed8;
  font-size: 18px;
  font-weight: 900;
  display: grid;
  place-items: center;
  line-height: 1;
}

/* floating chat window */
.ai-chat-window {
  position: fixed;
  right: 22px;
  bottom: 102px;
  width: min(380px, calc(100vw - 32px));
  max-height: 75vh;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(15, 23, 42, 0.94);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(10px);
  z-index: 1199;
}

.ai-chat-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: start;
}

.ai-chat-header h3 {
  margin: 0;
  color: #fff;
  font-size: 20px;
}

.ai-chat-header p {
  margin: 4px 0 0;
  font-size: 12px;
  opacity: 0.8;
  color: #fff;
}

.ai-rule {
  margin: 0;
  font-size: 12px;
  line-height: 1.5;
  opacity: 0.9;
}

.mode-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.chat-box {
  display: grid;
  gap: 10px;
  overflow-y: auto;
  max-height: 280px;
  padding-right: 4px;
}

.chat-msg {
  padding: 10px 12px;
  border-radius: 12px;
  line-height: 1.45;
  font-size: 14px;
}

.chat-msg.assistant {
  background: rgba(255, 255, 255, 0.12);
}

.chat-msg.user {
  background: rgba(29, 78, 216, 0.35);
}

.chat-input {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
}

@media (max-width: 640px) {
  .ai-launcher {
    right: 16px;
    bottom: 16px;
  }

  .ai-chat-window {
    right: 16px;
    bottom: 94px;
  }
}
</style>
