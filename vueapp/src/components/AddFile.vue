<script setup lang="ts">
import { computed, ref, triggerRef } from "vue";
import { useStore } from "../store/store";
import axios from "axios";

const props = defineProps<{
  show: boolean;
}>();

const selectedFile = ref<File | null>(null);
const fileInputRef = ref<HTMLInputElement | null>(null);

const s3Key = ref<string | null>(null);
const presignedUrl = ref<string | null>(null);
const selectedCourseId = ref<number | null>(null);

const store = useStore();

const emits = defineEmits(["updateTable", "close"]);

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
    courseID: selectedCourseId.value,
    size: selectedFile.value.size,
    contentType: selectedFile.value.type,
  };

  const response = await axios.post(server.value + "/uploadFile", parameters);

  s3Key.value = response.data.key;
  presignedUrl.value = response.data.uploadURL;

  if (s3Key.value != null && presignedUrl.value != null) {
    // store.addUserFiles(s3Key.value, parameters.fileName);
    store.fetchUserFiles();
    uploadToS3();
  }
}

async function uploadToS3() {
  try {
    if (selectedFile.value == null || presignedUrl.value == null) return;

    await axios.put(presignedUrl.value, selectedFile.value, {
      headers: {
        "Content-Type": selectedFile.value.type,
      },
    });

    // emits("updateTable");
  } catch (e) {
    console.log(e);
  }
}

function closeModal() {
  emits("close");
}

const userCourses = computed(() => {
  return store.dashConfig.courseList;
});
</script>
<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click="closeModal">
      <div class="modal-box" @click.stop>
        <h3>Upload Study Material</h3>

        <div class="form-group">
          <label>Select Course </label>
          <select class="form-input" v-model="selectedCourseId">
            <option v-for="course in userCourses" :value="course.course_id">
              {{ course.course_code }}
            </option>
          </select>
        </div>

        <div class="form-group">
          <label>File (PDF only)</label>
          <div class="upload-area" @click="triggerFileInput">
            <span v-if="!selectedFile">Click to select file</span>
            <span v-else>{{ selectedFile.name }}</span>
          </div>
          <input
            type="file"
            ref="fileInputRef"
            accept="application/pdf"
            @change="handleFileUpload"
            style="display: none"
          />
          <button class="btn-primary" type="button" @click="closeModal">
            Cancel
          </button>
          <button
            class="btn-primary"
            @click="triggerFileInput"
            :disabled="!selectedCourseId"
          >
            Upload & Save
          </button>
        </div>

        <div class="modal-actions"></div>
      </div>
    </div>
  </Teleport>
</template>

<style>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.7); /* Darker overlay */
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.modal-box {
  background: white;
  padding: 30px;
  border-radius: 16px;
  width: 450px; /* Fixed width prevents collapse */
  max-width: 90%;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.2);
  color: #1e293b; /* Dark text */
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
