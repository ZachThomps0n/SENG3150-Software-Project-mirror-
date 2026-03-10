<script setup lang="ts">
import axios from "axios";
import { useStore } from "../store/store";
import { computed, onMounted, ref, toRef, watch } from "vue";
import type { UsersContent } from "../types/FileTypes";
import { useDateFormat } from "@vueuse/core";

const store = useStore();
const props = defineProps<{
  courseID: number;
  userID: number;
  files: UsersContent[];
}>();

const server = computed(() => {
  return store.server;
});

const usersContent = ref<UsersContent[]>();
const bottomSlice = ref<number>(0);
const topSlice = ref<number>(5);
const presignedUrl = ref<string | null>(null);

function prevFiles() {
  if (bottomSlice.value == 0) return;

  bottomSlice.value = bottomSlice.value - 5;
  topSlice.value = topSlice.value - 5;
}

function nextFiles() {
  if (
    usersContent.value != undefined &&
    usersContent.value?.length <= topSlice.value
  )
    return;

  bottomSlice.value = bottomSlice.value + 5;
  topSlice.value = topSlice.value + 5;
}

async function retrieveSignedURL(userContent: UsersContent) {
  const parameters = {
    fileName: userContent.fileName,
    key: userContent.s3Key,
  };

  const response = await axios.get(server.value + "/retrieveFile", {
    params: parameters,
  });

  presignedUrl.value = response.data.presignedURL;
  downloadFile(userContent);
}

async function downloadFile(userContent: UsersContent) {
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
          v-for="userContent in files?.slice(bottomSlice, topSlice)"
          :key="userContent.s3Key"
          @click="retrieveSignedURL(userContent)"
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
