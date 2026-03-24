<script setup lang="ts">
import { ref } from "vue";
import AddFile from "../components/AddFile.vue";
import FilesTable from "../components/DashboardFilesTable.vue";
import router from "../router/router";

const updateTable = ref<boolean>(false);

const isModalOpen = ref<boolean>(false);
</script>
<template>
  <section class="card dash-card files-card">
    <div class="row">
      <div class="file-top">
        <h2 class="card-title col-4">My Files</h2>
        <button
          class="btn-ghost small col-4"
          type="button"
          @click="router.push('/files')"
        >
          Go to Files
        </button>
        <button
          class="btn-primary addBtn"
          type="button"
          @click="isModalOpen = true"
        >
          Upload File
        </button>
      </div>
      <AddFile
        :show="isModalOpen"
        @updateTable="updateTable = !updateTable"
        @close="isModalOpen = false"
      />
    </div>

    <div class="pt-2">
      <FilesTable class="m-0 p-0" />
    </div>
  </section>
</template>

<style scoped>
.file-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}
.card-title {
  margin: 0 0 8px;
  color: #fff;
}

.addBtn {
  white-space: nowrap;
  padding: 10px 14px;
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
