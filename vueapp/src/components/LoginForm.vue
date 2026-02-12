<script setup lang="ts">
import { ref } from "vue";

const emit = defineEmits(["login", "back"]);

const email = ref<string>("");
const password = ref<string>("");
const error = ref<string | null>(null);

function submitLogin() {
  error.value = null; //Reset error value for each submit

  if (!email.value || !password.value) {
    error.value = "Please fill in all the fields (Email & Password)";
    return;
  }

  if (password.value.length < 8) {
    error.value = "Please ensure the password it atleast 8 characters long";
    return;
  }
  console.log("emit");
  emit("login", {
    email: email.value,
    password: password.value,
  });
}

function back() {
  emit("back");
}
</script>
<template>
  <div class="row card-content">
    <div class="d-flex justify-content-center">
      <h3>Login</h3>
    </div>

    <div
      class="card-content align-items-center"
      style="width: 300px; padding: 15px"
    >
      <form class="">
        <div class="mb-3">
          <label
            for="email"
            class="form-label justify-content-start"
            style="padding-right: 15px"
            >Email address
          </label>
          <br />
          <input
            v-model="email"
            type="email"
            class="form-control justify-content-center"
            id="email"
            aria-describedby="emailHelp"
          />
        </div>
        <div class="mb-3">
          <label for="password" class="form-label justify-content-start"
            >Password
          </label>
          <br />
          <input
            v-model="password"
            type="password"
            class="form-control justify-content-center"
            id="password"
          />
        </div>
        <div v-if="error != null" class="mb-3 text-center text-danger">
          {{ error }}
          <!-- <div class="invalid-feedback d-block">
            
          </div> -->
        </div>

        <button class="btn btn-primary mt-2" @click.prevent="submitLogin">
          Submit
        </button>
        <button class="btn btn-primary mt-2" @click.prevent="back">back</button>
      </form>
    </div>
  </div>
</template>
