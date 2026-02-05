<script setup lang="ts"></script>
<template>
  <div class="row card-content">
    <div class="d-flex justify-content-center">
      <h3>Login</h3>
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
            type="password"
            class="form-control justify-content-center"
            id="password"
          />
        </div>
        <button type="submit" class="btn btn-primary mt-2">Submit</button>
      </form>
    </div>
  </div>
</template>
