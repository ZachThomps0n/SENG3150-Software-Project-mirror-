<script setup lang="ts">
import { ref } from "vue";

const emit = defineEmits(["signup", "back"]);

const email = ref<string>("");
const firstName = ref<string>("");
const lastName = ref<string>("");
const password = ref<string>("");
const error = ref<string | null>(null);

function submitSignup() {
  error.value = null; //Reset error value for each submit

  if (!email.value || !password.value) {
    error.value = "Please fill in all the fields (Email & Password)";
    return;
  }

  emit("signup", {
    email: email.value,
    password: password.value,
    firstName: firstName.value,
    lastName: lastName.value,
  });
}

function back() {
  emit("back");
}
</script>
<template>
  <div class="row card-content">
    <div class="d-flex justify-content-center">
      <h3>Sign Up</h3>
    </div>

    <div class="card-content align-items-center" style="padding: 15px">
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
          <label
            for="firstName"
            class="form-label justify-content-start"
            style="padding-right: 15px"
            >First Name
          </label>
          <br />
          <input
            v-model="firstName"
            type="text"
            class="form-control justify-content-center"
            id="firstName"
          />
        </div>
        <div class="mb-3">
          <label
            for="lastName"
            class="form-label justify-content-start"
            style="padding-right: 15px"
            >Last Name
          </label>
          <br />
          <input
            v-model="lastName"
            type="text"
            class="form-control justify-content-center"
            id="lastName"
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

        <button class="btn btn-primary mt-2" @click.prevent="submitSignup">
          Submit
        </button>
        <button class="btn btn-primary mt-2" @click.prevent="back">back</button>
      </form>
    </div>
  </div>
</template>
