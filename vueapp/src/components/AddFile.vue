<script setup lang="ts">
import { computed, ref } from "vue";
import { useStore } from "../store/store";
import axios from "axios";

const selectedFile = ref<File | null>(null);
const fileInputRef = ref<HTMLInputElement | null>(null);

const s3Key = ref<string | null>(null);
const presignedUrl = ref<string | null>(null);

const store = useStore();

const emits = defineEmits(["updateTable"]);

const server = computed(() => {
  return store.server;
});

const triggerFileInput = () => {
  fileInputRef.value?.click();
};

const handleFileUpload = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files.length > 0) {
    selectedFile.value = target.files[0];

    retrieveSignedURL();
  }
};

async function retrieveSignedURL() {
  if (!selectedFile.value) {
    alert("Please select a file first");
    return;
  }

  if (selectedFile.value.type !== "application/pdf") {
    alert("Please upload a pdf only");
    return;
  }

  const parameters = {
    fileName: selectedFile.value.name,
    size: selectedFile.value.size,
    contentType: selectedFile.value.type,
  };

  const response = await axios.post(server.value + "/uploadFile", parameters);

  s3Key.value = response.data.key;
  presignedUrl.value = response.data.uploadURL;

  if (s3Key.value != null && presignedUrl.value != null) uploadToS3();
}

async function uploadToS3() {
  try {
    if (selectedFile.value == null || presignedUrl.value == null) return;

    await axios.put(presignedUrl.value, selectedFile.value, {
      headers: {
        "Content-Type": selectedFile.value.type,
      },
    });
    emits("updateTable");
  } catch (e) {
    console.log(e);
  }
}
</script>
<template>
  <div class="w-100">
    <input
      type="file"
      ref="fileInputRef"
      accept="application/pdf"
      @change="handleFileUpload"
      style="display: none"
    />
    <button class="btn-primary addBtn" type="button" @click="triggerFileInput">
      + Add files
    </button>
  </div>
</template>
