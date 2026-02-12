<script setup lang="ts">
import { useRouter } from "vue-router";
import LoginForm from "../components/LoginForm.vue";
import SignupForm from "../components/SignupForm.vue";
import axios from "axios";
import { useStore } from "../store/store";
import { computed, ref } from "vue";

const router = useRouter();
const store = useStore();

const server = computed(() => {
  return store.server;
});

const showLoginForm = ref<boolean>(false);
const showSignupForm = ref<boolean>(false);

async function processLogin(data: any) {
  console.log(data);
  try {
    const requestData = {
      email: data.email,
      password: data.password,
    };

    const response = await axios.post(server.value + "/login", requestData);

    if (response.status) {
      router.push("/Dashboard");
    }
  } catch (error) {
    console.log(error);
  }
}

async function processSignup(data: any) {
  try {
    const requestData = {
      email: data.email,
      password: data.password,
      firstName: data.firstName,
      lastName: data.lastName,
    };

    const response = await axios.post(server.value + "/signup", requestData);
    console.log(response);
    if (response.status) {
      router.push("/Dashboard");
    }
  } catch (error) {
    console.log(error);
  }
}
</script>
<template>
  <div class="welcome-card">
    <div class="d-flex align-items-center justify-content-center">
      <div class="card">
        <SignupForm
          v-if="showSignupForm"
          @signup="processSignup"
          @back="showSignupForm = false"
        />

        <LoginForm
          v-if="showLoginForm"
          @login="processLogin"
          @back="showLoginForm = false"
        />

        <div v-if="!showSignupForm && !showLoginForm" class="row card-content">
          <div class="d-flex justify-content-center">
            <h3>Welcome to Study Buddy</h3>
          </div>
          <div class="card-content align-items-center" style="padding: 15px">
            <button
              class="btn btn-primary mt-2"
              :style="'margin-right: 10px;'"
              @click="showLoginForm = true"
            >
              Login
            </button>
            <button class="btn btn-primary mt-2" @click="showSignupForm = true">
              Sign Up
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<style>
.welcome-card {
  display: flex;
  justify-content: center;
  align-items: center;
  place-items: center;
  min-height: 100vh;
}
</style>
