<script setup lang="ts">
import axios from "axios";
import { useStore } from "../store/store";
import { computed, ref } from "vue";
import type { Content } from "../types/FileTypes";
import { useDateFormat } from "@vueuse/core";
import ModifyFile from "../components/ModifyFile.vue";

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
const presignedUrl = ref<string | null>(null);

const isModalOpen = ref<boolean>(false);
const updateTable = ref<boolean>(false);
const modifyFile = ref<Content>();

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

async function retrieveSignedURL(userContent: Content) {
  const parameters = {
    fileName: userContent.fileName,
    key: userContent.s3Key,
  };

  const endPoint =
    props.fileType === "course"
      ? server.value + "/retrieveCourseFile"
      : server.value + "/retrieveUserFile";

  const response = await axios.get(endPoint, {
    params: parameters,
  });

  presignedUrl.value = response.data.presignedURL;
  downloadFile(userContent);
}

async function downloadFile(userContent: Content) {
  try {
    if (presignedUrl.value == undefined) return;

    const response = await axios.get(presignedUrl.value, {
      responseType: "blob",
    });

    const blob = new Blob([response.data], {
      type: "application/pdf",
    });

    const url = window.URL.createObjectURL(blob);

    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", userContent.fileName);
    document.body.appendChild(link);
    link.click();

    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (e) {
    console.log("Download failed", e);
  }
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

  const response = await axios.post(
    server.value + "/deleteUserFile",
    parameters,
  );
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
          @click="retrieveSignedURL(file)"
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

.action-icon {
  width: 18px;
  height: 18px;
  cursor: pointer;
  transition: opacity 0.2s;
}
.action-icon:hover {
  opacity: 0.7;
}
</style>
