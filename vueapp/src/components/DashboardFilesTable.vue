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

/* Card wrapper */
.card {
  background: rgba(255, 255, 255, 0.1) !important;
  border: 1px solid rgba(255, 255, 255, 0.16) !important;
  border-radius: 16px !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  overflow: hidden;
  box-shadow: none !important;
}

/* Table base */
.table {
  margin: 0;
  border-radius: 14px;
  overflow: hidden;

  --bs-table-bg: transparent;
  --bs-table-color: #ffffff;
  --bs-table-border-color: rgba(255, 255, 255, 0.12);
  --bs-table-striped-bg: rgba(255, 255, 255, 0.04);
  --bs-table-striped-color: #ffffff;
  --bs-table-hover-bg: rgba(255, 255, 255, 0.08);
  --bs-table-hover-color: #ffffff;
}

/* Header */
thead,
.bg-light {
  background: rgba(255, 255, 255, 0.06) !important;
}

thead th {
  color: rgba(255, 255, 255, 0.7) !important;
  font-size: 12px;
  font-weight: 800 !important;
  letter-spacing: 0.04em;
  text-transform: uppercase;
  border: none !important;
  padding-top: 14px !important;
  padding-bottom: 14px !important;
}

/* Rows */
tbody tr {
  background: transparent !important;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  transition: background 0.2s ease;
}

tbody tr:hover {
  background: rgba(255, 255, 255, 0.08) !important;
}

tbody td {
  background: transparent !important;
  border: none !important;
  color: rgba(255, 255, 255, 0.85) !important;
}

/* Fix bootstrap text colors */
.text-dark {
  color: #ffffff !important;
}

.text-secondary,
.small,
.text-muted {
  color: rgba(255, 255, 255, 0.7) !important;
}

/* File icon */
.bi-file-earmark-text {
  color: rgba(255, 255, 255, 0.9) !important;
}

/* Pagination row */
.row {
  margin: 0 !important;
  padding: 12px 14px 14px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.col,
.col-6 {
  padding-left: 0 !important;
  padding-right: 0 !important;
}

/* Buttons */
.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 999px;
  padding: 10px 14px;
  font-weight: 800;
  cursor: pointer;
  min-width: 42px;
  transition: all 0.2s ease;
}

.btn-primary:hover {
  background: #e5e7eb;
  transform: translateY(-1px);
}

/* Mobile polish */
@media (max-width: 768px) {
  thead th {
    font-size: 11px;
  }

  tbody td {
    font-size: 13px;
  }
}
</style>