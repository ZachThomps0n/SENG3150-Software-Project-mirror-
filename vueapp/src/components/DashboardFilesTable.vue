<script setup lang="ts">
import { useStore } from "../store/store";
import { computed, ref } from "vue";
import { useDateFormat } from "@vueuse/core";
import { useFileDownload } from "../helpers/downloadBlob";

const store = useStore();

const bottomSlice = ref<number>(0);
const topSlice = ref<number>(5);

const presignedUrl = ref<string | null>(null);

const server = computed(() => {
  return store.server;
});

const userFiles = computed(() => {
  return store.allFiles;
});

function formatFileSize(bytes: number) {
  if (bytes == 0) return 0;
  const decimalPoints = 2;
  let formattedFileSize;

  const megaBytes = Math.pow(1024, 2);
  const conversion = bytes / megaBytes;
  formattedFileSize = conversion.toFixed(decimalPoints) + "MB";

  if (conversion > 1000) {
    const gigaBytes = megaBytes / 1024;
    formattedFileSize = gigaBytes.toFixed(decimalPoints) + "GB";
  }

  return formattedFileSize;
}

function prevFiles() {
  if (bottomSlice.value == 0) return;

  bottomSlice.value = bottomSlice.value - 5;
  topSlice.value = topSlice.value - 5;
}

function nextFiles() {
  if (userFiles.value != undefined && userFiles.value?.length <= topSlice.value)
    return;

  bottomSlice.value = bottomSlice.value + 5;
  topSlice.value = topSlice.value + 5;
}
</script>
<template>
  <div class="card shadow-sm border-0 rounded-3 overflow-hidden">
    <table class="table table-striped table-hover mb-0 align-middle">
      <thead class="bg-light">
        <tr>
          <th class="ps-4 border-0 text-uppercase small fw-bold text-muted">
            File Name
          </th>
          <th class="border-0 text-uppercase small fw-bold text-muted">
            Created At
          </th>
          <th class="border-0 text-uppercase small fw-bold text-muted">
            File Size
          </th>
        </tr>
      </thead>
      <tbody>
        <tr
          v-for="userContent in userFiles?.slice(bottomSlice, topSlice)"
          :key="userContent.s3Key"
          @click="useFileDownload(userContent.s3Key, userContent.fileName)"
        >
          <td class="ps-4 py-3">
            <div class="d-flex align-items-center">
              <i class="bi bi-file-earmark-text text-primary me-3 fs-5"></i>
              <span class="fw-semibold text-dark">{{
                userContent.fileName
              }}</span>
            </div>
          </td>
          <td class="text-secondary small">
            {{ useDateFormat(userContent.createdAt, "DD/MM/YY, HH:mm") }}
          </td>
          <td class="text-secondary small">
            {{ formatFileSize(userContent.fileSize) }}
          </td>
        </tr>
      </tbody>
    </table>
    <div class="row">
      <div class="col-6 d-flex justify-content-end">
        <button type="button" class="btn-primary" @click="prevFiles">‹</button>
      </div>
      <div class="col flex-grow-1">
        <button type="button" class="btn-primary" @click="nextFiles">›</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.table-hover tbody tr:hover {
  cursor: pointer;
}

.table-striped {
  --bs-table-striped-bg: #faf8f8;
  --bs-table-bg: #ffffff;
}

.table {
  border-radius: 14px;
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
</style>
