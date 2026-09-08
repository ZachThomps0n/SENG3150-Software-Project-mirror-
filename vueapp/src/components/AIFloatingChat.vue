<script setup lang="ts">
import { ref } from "vue";
import { useStore } from "../store/store";
import axios from "axios";

type AiMode =
  | "Explain a topic"
  | "Quiz me"
  | "Help me revise"
  | "Give me hints"
  | "Reflect with me"
  | "Summarise notes";

const store = useStore();

const server = store.server;

/* Floating AI Chat */
const aiOpen = ref(false);
const aiMode = ref<AiMode>("Explain a topic");
const aiInput = ref<string>("");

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

async function sendAiPrompt() {
  if (!aiInput.value.trim()) return;

  const userText = aiInput.value.trim();
  aiMessages.value.push({ role: "user", text: userText });

  const parameters = {
    mode: aiMode.value,
    message: userText,
  };

  aiInput.value = "";
  const response = await axios.post(server + "/ai-guided-chat", parameters);

  aiMessages.value.push({
    role: "assistant",
    text: response.data.message,
  });
}
</script>

<template>
  <button class="ai-launcher" @click="toggleAi" aria-label="Open AI chat">
  <span class="ai-avatar">AI</span>
</button>

<section v-if="aiOpen" class="ai-chat-window">
  <div class="ai-chat-header">
    <div>
      <h3>Buddy</h3>
      <p>Guided study support</p>
    </div>
  </div>

  <p class="ai-rule">
    StudyBuddy AI helps with revision, planning, reflection, and hints. It
    does not complete assessed work.
  </p>

  <div class="mode-grid">
    <button class="mode-btn" @click="chooseMode('Explain a topic')">
      Explain
    </button>
    <button class="mode-btn" @click="chooseMode('Help me revise')">
      Revise
    </button>
    <button class="mode-btn" @click="chooseMode('Give me hints')">
      Hints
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
    <button class="send-btn" @click="sendAiPrompt">Send</button>
  </div>
</section>
</template>

<style scoped>
.ai-launcher {
  position: fixed;
  right: 28px;
  bottom: 28px;
  width: 76px;
  height: 76px;
  border: none;
  border-radius: 999px;

  /* brighter + contrast */
  background: linear-gradient(180deg, #3b82f6, #1d4ed8);

  color: #fff;
  font-weight: 900;
  font-size: 18px;

  box-shadow: 
    0 18px 40px rgba(0, 0, 0, 0.35),
    0 0 0 4px rgba(255, 255, 255, 0.15); /* glow ring */

  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;

  z-index: 1200;

  transition: all 0.2s ease;
}

.ai-launcher:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 
    0 22px 50px rgba(0, 0, 0, 0.4),
    0 0 0 6px rgba(255, 255, 255, 0.2);
}

.ai-avatar {
  font-size: 18px;
  font-weight: 900;
  letter-spacing: 1px;
}
.ai-chat-window {
  position: fixed;
  right: 22px;
  bottom: 102px;
  width: min(400px, calc(100vw - 32px));
  max-height: 75vh;
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(10, 25, 74, 0.96);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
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
  font-size: 28px;
  font-weight: 900;
  letter-spacing: -0.02em;
}

.ai-chat-header p {
  margin: 4px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.78);
  font-weight: 700;
}

.ai-rule {
  margin: 0;
  font-size: 13px;
  line-height: 1.55;
  color: rgba(255, 255, 255, 0.9);
}

.mode-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.mode-btn {
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border-radius: 14px;
  padding: 12px 14px;
  font-weight: 800;
  font-size: 15px;
  cursor: pointer;
  transition:
    background 0.18s ease,
    transform 0.18s ease,
    border-color 0.18s ease;
}

.mode-btn:hover {
  background: rgba(255, 255, 255, 0.18);
  border-color: rgba(255, 255, 255, 0.28);
  transform: translateY(-1px);
}

.mode-btn:focus-visible {
  outline: 2px solid #ffffff;
  outline-offset: 2px;
}

.chat-box {
  display: grid;
  gap: 10px;
  overflow-y: auto;
  max-height: 280px;
  padding-right: 4px;
}

.chat-msg {
  padding: 12px 14px;
  border-radius: 14px;
  line-height: 1.5;
  font-size: 14px;
  word-break: break-word;
}

.chat-msg.assistant {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.chat-msg.user {
  background: rgba(29, 78, 216, 0.45);
  color: #fff;
}

.chat-input {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
  align-items: center;
}

.chat-input input {
  min-width: 0;
  height: 48px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  padding: 0 14px;
  font-size: 15px;
  outline: none;
}

.chat-input input::placeholder {
  color: rgba(255, 255, 255, 0.58);
}

.chat-input input:focus {
  border-color: rgba(255, 255, 255, 0.34);
  background: rgba(255, 255, 255, 0.13);
}

.send-btn {
  height: 48px;
  padding: 0 18px;
  border: none;
  border-radius: 999px;
  background: #ffffff;
  color: #1d4ed8;
  font-weight: 900;
  font-size: 15px;
  cursor: pointer;
  transition:
    background 0.18s ease,
    transform 0.18s ease;
}

.send-btn:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.send-btn:focus-visible {
  outline: 2px solid #ffffff;
  outline-offset: 2px;
}

@media (max-width: 640px) {
  .ai-launcher {
    right: 16px;
    bottom: 16px;
    width: 62px;
    height: 62px;
  }

  .ai-chat-window {
    right: 16px;
    bottom: 88px;
    width: calc(100vw - 24px);
    max-height: 72vh;
    padding: 16px;
  }

  .mode-grid {
    grid-template-columns: 1fr 1fr;
  }

  .chat-input {
    grid-template-columns: 1fr;
  }

  .send-btn {
    width: 100%;
  }
}
</style>