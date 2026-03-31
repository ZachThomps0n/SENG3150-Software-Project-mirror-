<script setup lang="ts">
import { ref } from "vue";

type AiMode =
  | "Explain a topic"
  | "Quiz me"
  | "Help me revise"
  | "Give me hints"
  | "Reflect with me"
  | "Summarise notes";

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
</template>

<style scoped>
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
