<script setup lang="ts">
import axios from "axios";
import { useStore } from "../store/store";
import { computed, onMounted, ref } from "vue";
import { UsersContent } from "../types/FileTypes";
import { useDateFormat } from "@vueuse/core";

const store = useStore();
const a = 10;

const usersContent = ref<UsersContent[]>();

const server = computed(() => {
  return store.server;
});

onMounted(() => {
  getAllUserFiles();
});

async function getAllUserFiles() {
  try {
    const requestData = {
      userId: 1,
    };

    const response = await axios.get(server.value + "/allUserFiles", {
      params: requestData,
    });

    usersContent.value = response.data.usersContent;
  } catch (e) {
    console.log(e);
  }
}

function formatDateTime() {}
</script>
<template>
  <table class="table">
    <thead>
      <tr>
        <th>File Name</th>
        <th>File Created At</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="userContent in usersContent">
        <th>{{ userContent.fileName }}</th>
        <th>
          {{ useDateFormat(userContent.createdAt, "YYYY HH:mm, MMMM DD") }}
        </th>
      </tr>
    </tbody>
  </table>
</template>
