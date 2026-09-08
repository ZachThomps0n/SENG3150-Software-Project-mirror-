<script setup lang="ts">
import { computed, ref } from "vue";
import { useStore } from "../store/store";
import axios from "axios";
import type { Content } from "../types/FileTypes";

const props = defineProps<{
  show: boolean;
  file: Content;
}>();

const newFileName = ref<string>(props.file.fileName);

const store = useStore();
const server = computed(() => {
  return store.server;
});
const emits = defineEmits(["updateTable", "close"]);

function closeModal() {
  emits("close");
}

async function saveChanges() {
  const parameters = {
    key: props.file.s3Key,
    fileName: newFileName.value,
  };

  const response = await axios.post(
    server.value + "/renameUserFile",
    parameters,
  );
  store.fetchUserFiles();
  emits("updateTable");
  emits("close");
}
</script>
<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click="closeModal">
      <div class="modal-box" @click.stop>
        <h3>Modify your Study Material</h3>

        <div class="form-group">
          <label>File Name:</label>
          <input
            class="pl-2 m-2"
            type="text"
            id="fileName"
            v-model="newFileName"
          />

          <button
            class="btn-primary"
            @click="saveChanges"
            :disabled="!newFileName"
          >
            Save Changes
          </button>
        </div>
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
