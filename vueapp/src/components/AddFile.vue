<script setup lang="ts">
import { computed, ref } from "vue";
import { useStore } from "../store/store";
import axios from "axios";

const props = defineProps<{
  show: boolean;
}>();

const selectedFile = ref<File>();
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

  let formattedFileName = selectedFile.value.name.replace(/\.pdf$/i, "");

  const parameters = {
    fileName: formattedFileName,
    courseID: selectedCourseId.value,
    size: selectedFile.value.size,
    contentType: selectedFile.value.type,
  };

  const response = await axios.post(server.value + "/uploadFile", parameters);

  s3Key.value = response.data.key;
  presignedUrl.value = response.data.uploadURL;

  if (s3Key.value != null && presignedUrl.value != null) {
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
    emits("close");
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
  inset: 0;
  background: rgba(2, 8, 23, 0.62);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  z-index: 9999;
}

.modal-box {
  width: min(460px, 92vw);
  padding: 24px;
  border-radius: 20px;
  background: rgba(10, 25, 74, 0.96);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  color: #ffffff;
}

.modal-box h3 {
  margin: 0 0 18px;
  font-size: 30px;
  font-weight: 900;
  letter-spacing: -0.02em;
  color: #ffffff;
}

.form-group {
  display: grid;
  gap: 8px;
  margin-bottom: 16px;
}

.form-group label {
  font-size: 14px;
  font-weight: 800;
  color: rgba(255, 255, 255, 0.9);
}

.form-input {
  width: 100%;
  height: 46px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
  padding: 0 14px;
  font-size: 15px;
  font-weight: 700;
  outline: none;
}

.form-input:focus {
  border-color: rgba(255, 255, 255, 0.34);
  background: rgba(255, 255, 255, 0.14);
}

.form-input option {
  color: #0f172a;
  background: #ffffff;
}

.upload-area {
  min-height: 54px;
  border-radius: 16px;
  border: 1px dashed rgba(255, 255, 255, 0.28);
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.82);
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 14px;
  font-weight: 700;
  cursor: pointer;
  transition:
    background 0.18s ease,
    border-color 0.18s ease,
    transform 0.18s ease;
}

.upload-area:hover {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(255, 255, 255, 0.42);
  transform: translateY(-1px);
}

.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  flex-wrap: wrap;
  margin-top: 18px;
}

.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 999px;
  padding: 12px 18px;
  font-weight: 900;
  cursor: pointer;
  transition:
    background 0.18s ease,
    transform 0.18s ease,
    opacity 0.18s ease;
}

.btn-primary:hover {
  background: rgba(255, 255, 255, 0.92);
  transform: translateY(-1px);
}

.btn-primary:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  transform: none;
}

.form-group > .btn-primary {
  margin-top: 10px;
  margin-right: 10px;
}

@media (max-width: 640px) {
  .modal-box {
    padding: 20px;
  }

  .modal-box h3 {
    font-size: 24px;
  }

  .form-group > .btn-primary {
    width: 100%;
    margin-right: 0;
  }
}
</style>