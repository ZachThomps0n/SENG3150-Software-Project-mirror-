<script setup lang="ts">
import axios from "axios";
import { useStore } from "../store/store";
import { computed, ref, watch } from "vue";
import type { Content } from "../types/FileTypes";
import { useDateFormat } from "@vueuse/core";
import ModifyFile from "../components/ModifyFile.vue";
import { useFileDownload } from "../helpers/downloadBlob";

const store = useStore();
const props = defineProps<{
  fileType: string;
  courseID: number;
  userID: number;
  files: Content[];
}>();

const server = computed(() => {
  return store.server;
});
const emit = defineEmits(["updateTabbleTrigger"]);

const bottomSlice = ref<number>(0);
const topSlice = ref<number>(5);

const isModalOpen = ref<boolean>(false);
const updateTable = ref<boolean>(false);
const modifyFile = ref<Content>();

watch(
  () => updateTable.value,
  () => emit("updateTabbleTrigger"),
);

function prevFiles() {
  if (bottomSlice.value == 0) return;

  bottomSlice.value = bottomSlice.value - 5;
  topSlice.value = topSlice.value - 5;
}

function nextFiles() {
  if (props.files != undefined && props.files?.length <= topSlice.value) return;

  bottomSlice.value = bottomSlice.value + 5;
  topSlice.value = topSlice.value + 5;
}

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

async function editFile(file: Content) {
  modifyFile.value = file;
  isModalOpen.value = true;
}

async function deleteFile(file: Content) {
  const parameters = {
    key: file.s3Key,
    fileName: file.fileName,
  };

  await axios.post(server.value + "/deleteUserFile", parameters);
  store.fetchUserFiles();
  emit("updateTabbleTrigger");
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
          <th
            v-if="fileType !== 'course'"
            class="border-0"
            style="width: 100px"
          ></th>
        </tr>
      </thead>
      <tbody>
        <tr
          v-for="file in files?.slice(bottomSlice, topSlice)"
          :key="file.s3Key"
          @click="useFileDownload(file.s3Key, file.fileName)"
          class="position-relative"
        >
          <td class="ps-4 py-3">
            <div class="d-flex align-items-center">
              <i class="bi bi-file-earmark-text text-primary me-3 fs-5"></i>
              <span
                class="fw-semibold text-dark text-truncate"
                style="max-width: 250px"
              >
                {{ file.fileName }}
              </span>
            </div>
          </td>
          <td class="text-secondary small">
            {{ useDateFormat(file.createdAt, "DD/MM/YY, HH:mm") }}
          </td>
          <td class="text-secondary small">
            {{ formatFileSize(file.fileSize) }}
          </td>

          <td v-if="fileType !== 'course'" class="text-end pe-4">
            <div class="d-flex justify-content-end gap-2">
              <img
                src="../assets/icons/pen-to-square-solid-full.svg"
                alt="Edit"
                class="action-icon"
                @click.stop="editFile(file)"
              />
              <img
                src="../assets/icons/circle-minus-solid-full.svg"
                alt="Delete"
                class="action-icon"
                @click.stop="deleteFile(file)"
              />
            </div>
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
  <div v-if="isModalOpen && modifyFile != undefined">
    <ModifyFile
      :show="isModalOpen"
      @update-table="updateTable = !updateTable"
      @close="isModalOpen = false"
      :file="modifyFile"
    />
  </div>
</template>
<style scoped>
.table-hover tbody tr:hover {
  cursor: pointer;
}

/* Outer wrapper */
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
  --bs-table-active-bg: rgba(255, 255, 255, 0.1);
  --bs-table-active-color: #ffffff;
}

/* Header */
thead,
.bg-light {
  background: rgba(255, 255, 255, 0.06) !important;
}

thead th {
  color: rgba(255, 255, 255, 0.72) !important;
  font-size: 12px;
  font-weight: 800 !important;
  letter-spacing: 0.04em;
  text-transform: uppercase;
  border: none !important;
  padding-top: 14px !important;
  padding-bottom: 14px !important;
}

/* Body rows */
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
  color: rgba(255, 255, 255, 0.84) !important;
  vertical-align: middle;
}

/* Text overrides for Bootstrap utility classes */
.text-dark,
.fw-semibold.text-dark {
  color: #ffffff !important;
}

.text-muted,
.text-secondary {
  color: rgba(255, 255, 255, 0.72) !important;
}

.small {
  color: rgba(255, 255, 255, 0.76) !important;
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
  background: transparent;
}

.col,
.col-6 {
  padding-left: 0 !important;
  padding-right: 0 !important;
}

/* Pager buttons */
.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 999px;
  padding: 10px 14px;
  font-weight: 800;
  cursor: pointer;
  min-width: 42px;
  transition:
    background 0.2s ease,
    transform 0.2s ease;
}

.btn-primary:hover {
  background: #e5e7eb;
  transform: translateY(-1px);
}

/* Action icons */
.action-icon {
  width: 18px;
  height: 18px;
  cursor: pointer;
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.action-icon:hover {
  opacity: 0.7;
  transform: scale(1.05);
}

/* Mobile */
@media (max-width: 768px) {
  thead th {
    font-size: 11px;
  }

  tbody td {
    font-size: 13px;
  }

  .btn-primary {
    padding: 9px 13px;
  }
}
</style>
