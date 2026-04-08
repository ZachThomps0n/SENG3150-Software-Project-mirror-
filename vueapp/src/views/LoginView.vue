<
<script setup lang="ts">
import { useRouter } from "vue-router";
import { ref, onMounted } from "vue";
import { useStore } from "../store/store";
import axios from "axios";
import type { User } from "../types/General.types";

const notice = ref("");
const router = useRouter();
const error = ref<string | null>(null);
const store = useStore();
const server = store.server;

const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID as string;

declare global {
  interface Window {
    google?: any;
  }
}

function renderGoogleButton() {
  const g = window.google;
  const buttonTarget = document.getElementById("googleBtn");

  if (!g?.accounts?.id || !buttonTarget) {
    return false;
  }

  buttonTarget.innerHTML = "";

  g.accounts.id.initialize({
    client_id: clientId,
    callback: handleGoogleCredentialResponse,
  });

  g.accounts.id.renderButton(buttonTarget, {
    theme: "outline",
    size: "large",
    width: 320,
    shape: "pill",
    text: "signin_with",
  });

  error.value = null;
  return true;
}

function waitForGoogleScript(retries = 20) {
  const loaded = renderGoogleButton();

  if (loaded) return;

  if (retries <= 0) {
    error.value = "Google Sign-In script not loaded. Please refresh again.";
    return;
  }

  setTimeout(() => {
    waitForGoogleScript(retries - 1);
  }, 300);
}

onMounted(() => {
  const token = localStorage.getItem("token");

  if (token != null && !store.isTokenExpired(token)) {
    router.push("/dashboard");
  }
  const msg = localStorage.getItem("studybuddy_notice");
  if (msg) {
    notice.value = msg;
    localStorage.removeItem("studybuddy_notice");
  }

  if (!clientId) {
    error.value = "Missing VITE_GOOGLE_CLIENT_ID";
    return;
  }

  waitForGoogleScript();
});

async function handleGoogleCredentialResponse(response: any) {
  try {
    error.value = null;
    const payload = {
      credential: response.credential,
    };
    const res = await axios.post(server + "/auth/google", payload, {
      headers: {
        "Content-Type": "application/json",
      },
    });

    const data = await res.data;

    localStorage.setItem("studybuddy_user", JSON.stringify(data));
    localStorage.setItem("token", data.token);

    window.dispatchEvent(new Event("storage"));

    store.setUserId(data.userId);
    store.setUserToken(data.token);

    await store.fetchDashConfig();
    await store.fetchUserFiles();

    router.push("/dashboard");
  } catch (err: any) {
    if (err.response?.status === 401 || err.response?.status === 403) {
      localStorage.removeItem("studybuddy_user");
      store.userToken = "";
      error.value = "Session expired. Please sign in again.";
    } else {
      error.value =
        "Failed to login, please try again. \n If this continues contact support.";
      console.error(err);
    }
  }
}
</script>

<template>
  <main class="page auth">
    <div v-if="notice" class="notice">{{ notice }}</div>
    <section class="auth-card">
      <!-- Left panel -->
      <div class="auth-left">
        <div class="brand">
          <div class="logo">S</div>
          <div class="name">StudyBuddy</div>
        </div>
        <p class="tagline">Study Smart. Build better study sessions.</p>
      </div>

      <!-- Right panel -->
      <div class="auth-right">
        <h2 class="title">Login to StudyBuddy</h2>
        <p class="hint">
          Continue with Google to access your dashboard, plans, and focus
          sessions.
        </p>

        <div id="googleBtn" class="google-btn"></div>

        <p v-if="error" class="error">{{ error }}</p>

        <div class="divider">
          <span>Don't have an account?</span>
        </div>

        <RouterLink to="/signup" class="link-btn">Create an account</RouterLink>

        <p class="legal">
          By continuing, you agree to our
          <RouterLink to="/terms">Terms</RouterLink> and acknowledge our
          <RouterLink to="/privacy">Privacy</RouterLink> practices.
        </p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.auth {
  min-height: calc(100vh - 140px); /* accounts for header + footer */
  display: grid;
  place-items: center;
  padding: 34px 18px;
}

.auth-card {
  width: min(980px, 94vw);
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 28px 80px rgba(0, 0, 0, 0.2);
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
}

/* LEFT */
.auth-left {
  padding: 44px 38px;
  color: white;
  background:
    radial-gradient(
      1200px 500px at 15% 20%,
      rgba(255, 255, 255, 0.14),
      transparent 60%
    ),
    linear-gradient(180deg, #0b4aa6, #0a3f92);
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.welcome {
  margin: 0 0 10px;
  opacity: 0.9;
  font-weight: 600;
  letter-spacing: 0.2px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.logo {
  width: 44px;
  height: 44px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  display: grid;
  place-items: center;
  font-weight: 900;
  font-size: 18px;
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.name {
  font-size: 24px;
  font-weight: 900;
  letter-spacing: 0.2px;
}

.tagline {
  margin: 6px 0 0;
  opacity: 0.92;
  max-width: 34ch;
  line-height: 1.45;
  font-weight: 600;
}

/* RIGHT */
.auth-right {
  padding: 38px 34px;
  background: rgba(248, 250, 252, 0.96);
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 900;
  color: #0f172a;
  letter-spacing: -0.2px;
}

.hint {
  margin: 0 0 18px;
  color: #475569;
  line-height: 1.5;
  font-weight: 600;
  font-size: 14.5px;
}

/* Google button container */
.google-btn {
  margin: 10px 0 8px;
  display: grid;
  justify-content: start;
}

/* error */
.error {
  margin: 12px 0 0;
  color: #b91c1c;
  font-weight: 800;
  font-size: 13px;
}

/* divider */
.divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 20px 0 12px;
  color: #64748b;
  font-weight: 800;
  font-size: 13px;
}

.divider::before,
.divider::after {
  content: "";
  height: 1px;
  background: rgba(15, 23, 42, 0.12);
  flex: 1;
}

/* secondary link button */
.link-btn {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 48px;
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.14);
  background: white;
  color: #0f172a;
  font-weight: 900;
  text-decoration: none;
  transition:
    background 0.15s ease,
    border-color 0.15s ease;
}

.link-btn:hover {
  background: #f8fafc;
  border-color: rgba(15, 23, 42, 0.28);
}

.legal {
  margin: 14px 0 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.4;
}

.legal a {
  color: #0b4aa6;
  font-weight: 900;
  text-decoration: none;
}

.legal a:hover {
  text-decoration: underline;
}

.notice {
  width: min(980px, 94vw);
  margin: 0 auto 16px;
  padding: 12px 16px;
  border-radius: 12px;
  background: rgba(11, 74, 166, 0.1);
  border: 1px solid rgba(11, 74, 166, 0.22);
  color: red;
  font-weight: 800;
  text-align: center;
}

/* Responsive */
@media (max-width: 900px) {
  .auth-card {
    grid-template-columns: 1fr;
  }

  .auth-left {
    padding: 28px 24px;
  }

  .auth-right {
    padding: 28px 24px;
  }

  .title {
    font-size: 26px;
  }
}
</style>
