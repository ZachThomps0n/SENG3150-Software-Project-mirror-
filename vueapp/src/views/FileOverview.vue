<script setup lang="ts">
import { computed, ref, watch } from "vue";
import { useStore } from "../store/store";
import AddFile from "../components/AddFile.vue";
import FilesTable from "../components/DashboardFilesTable.vue";
import router from "../router/router";

const updateTable = ref<boolean>(false);

const presignedURL = ref<string | undefined>(undefined);
const isModalOpen = ref<boolean>(false);
</script>
<template>
  <section class="card dash-card files-card">
    <div class="row">
      <h2 class="card-title col-4">My Files</h2>
      <button
        class="btn-ghost small col-4"
        type="button"
        @click="router.push('/files')"
      >
        Go to Files
      </button>
      <button
        class="col flex-grow-1 btn-primary addBtn"
        type="button"
        @click="isModalOpen = true"
      >
        Upload File
      </button>
      <AddFile
        :show="isModalOpen"
        @updateTable="updateTable = !updateTable"
        @close="isModalOpen = false"
      />
    </div>

    <div class="pt-2">
      <FilesTable class="m-0 p-0" :updateTableTrigger="updateTable" />
    </div>
  </section>
</template>

<style scoped>
.card-title {
  margin: 0 0 8px;
  color: #fff;
}

.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 10px;
  padding: 10px 14px;
  font-weight: 800;
  cursor: pointer;
}

.btn-primary:hover {
  background: #e5e7eb;
}

.files-card {
  padding-bottom: 22px;
}
.files-box {
  margin-top: 10px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.16);
  min-height: 160px;
  display: grid;
  place-items: center;
}
.files-text {
  margin: 0;
  text-align: center;
  color: rgba(255, 255, 255, 0.86);
  line-height: 1.4;
}

.btn-ghost {
  padding: 12px 20px;
  border-radius: 999px;
  font-weight: 800;
  cursor: pointer;
  transition: 0.2s ease;
  background: rgba(255, 255, 255, 0.12);
  border: 2px solid rgba(255, 255, 255, 0.55);
  color: #fff;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* smaller pill */
.btn-ghost.small {
  padding: 10px 14px;
}
</style>
