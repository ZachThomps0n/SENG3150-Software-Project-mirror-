<script setup lang="ts">
import { computed, ref } from "vue";
import { useStore } from "../store/store";
import AddFile from "../components/AddFile.vue";
import FilesTable from "../components/FilesTable.vue";
</script>
<template>
  <section class="card dash-card files-card">
    <div class="row">
      <h2 class="card-title col-10">My Files</h2>
      <AddFile />
    </div>

    <div class="files-box">
      <p class="files-text">
        <FilesTable />
        This will contain PDF views of their documents <br />
        (e.g. Flash cards, quizzes, notes, etc.)
      </p>
    </div>
  </section>
</template>
