<script setup lang="ts">
import { ref } from "vue";
import AddFile from "../components/AddFile.vue";
import FilesTable from "../components/DashboardFilesTable.vue";
import router from "../router/router";

const updateTable = ref<boolean>(false);

const isModalOpen = ref<boolean>(false);

</script>

<template>

  <div class="files-overview">

    <AddFile

      :show="isModalOpen"

      @updateTable="updateTable = !updateTable"

      @close="isModalOpen = false"

    />

    <FilesTable class="files-table" />

  </div>

</template>

<style scoped>

.files-overview {

  width: 100%;

}

.files-table {

  margin: 0;

  padding: 0;

}

</style>