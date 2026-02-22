<script setup lang="ts">
import { computed, ref } from "vue";
import { useFilesStore } from "../store/filesStore";
import { useSubjectsStore } from "../store/subjectsStore";

const filesStore = useFilesStore();
const subjectsStore = useSubjectsStore();

const selectedSubjectId = ref<string>(""); // filter
const uploadSubjectId = ref<string>(""); // assign on upload

const renameId = ref<string | null>(null);
const renameValue = ref<string>("");

const filteredFiles = computed(() => {
  if (!selectedSubjectId.value) return filesStore.files;
  return filesStore.filesForSubject(selectedSubjectId.value);
});

function prettySize(bytes: number) {
  if (bytes < 1024) return `${bytes} B`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(1)} KB`;
  const mb = kb / 1024;
  return `${mb.toFixed(1)} MB`;
}

async function onPickFiles(e: Event) {
  const input = e.target as HTMLInputElement;
  const list = input.files;
  if (!list || list.length === 0) return;

  for (const f of Array.from(list)) {
    // Optional preview for PDFs/images (base64). Fine for small files. For big PDFs, later do backend.
    const shouldPreview = f.type.includes("pdf") || f.type.startsWith("image/");
    const dataUrl = shouldPreview ? await readAsDataUrl(f) : undefined;

    filesStore.addFile({
      name: f.name,
      size: f.size,
      type: f.type || "application/octet-stream",
      subjectId: uploadSubjectId.value || undefined,
      dataUrl,
    });
  }

  input.value = "";
}

function readAsDataUrl(file: File) {
  return new Promise<string>((resolve) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.readAsDataURL(file);
  });
}

function startRename(id: string, currentName: string) {
  renameId.value = id;
  renameValue.value = currentName;
}

function saveRename() {
  if (!renameId.value) return;
  filesStore.renameFile(renameId.value, renameValue.value);
  renameId.value = null;
  renameValue.value = "";
}

function cancelRename() {
  renameId.value = null;
  renameValue.value = "";
}

function openPreview(fileId: string) {
  const f = filesStore.files.find((x) => x.id === fileId);
  if (!f?.dataUrl) return;
  window.open(f.dataUrl, "_blank");
}
</script>

<template>
  <main class="page">
    <section class="wrap">
      <header class="head">
        <div>
          <h1 class="title">My Files</h1>
          <p class="sub">Upload and manage your study files (PDFs, images, notes).</p>
        </div>

        <div class="actions">
          <label class="select">
            <span>Filter</span>
            <select v-model="selectedSubjectId">
              <option value="">All subjects</option>
              <option v-for="s in subjectsStore.subjects" :key="s.id" :value="s.id">
                {{ s.name }}
              </option>
            </select>
          </label>

          <label class="select">
            <span>Upload to</span>
            <select v-model="uploadSubjectId">
              <option value="">No subject</option>
              <option v-for="s in subjectsStore.subjects" :key="s.id" :value="s.id">
                {{ s.name }}
              </option>
            </select>
          </label>

          <label class="uploadBtn">
            <input type="file" multiple @change="onPickFiles" />
            Upload files
          </label>
        </div>
      </header>

      <section class="card">
        <div v-if="filteredFiles.length === 0" class="empty">
          No files yet. Upload something to get started.
        </div>

        <div v-else class="list">
          <div v-for="f in filteredFiles" :key="f.id" class="row">
            <div class="meta">
              <div class="name">
                <template v-if="renameId === f.id">
                  <input v-model="renameValue" class="renameInput" />
                </template>
                <template v-else>
                  {{ f.name }}
                </template>
              </div>

              <div class="info">
                <span>{{ prettySize(f.size) }}</span>
                <span>•</span>
                <span>{{ new Date(f.uploadedAt).toLocaleString() }}</span>
                <span v-if="f.subjectId">
                  •
                  <strong>{{ subjectsStore.byId(f.subjectId)?.name ?? "Subject" }}</strong>
                </span>
              </div>
            </div>

            <div class="btns">
              <button v-if="f.dataUrl" class="btn ghost" @click="openPreview(f.id)">Preview</button>

              <template v-if="renameId === f.id">
                <button class="btn" @click="saveRename">Save</button>
                <button class="btn ghost" @click="cancelRename">Cancel</button>
              </template>
              <template v-else>
                <button class="btn ghost" @click="startRename(f.id, f.name)">Rename</button>
              </template>

              <button class="btn danger" @click="filesStore.removeFile(f.id)">Delete</button>
            </div>
          </div>
        </div>
      </section>

      <p class="note">
        Tip: This is saved locally (browser storage) for now. When we connect Spring Boot, uploads will go to the server.
      </p>
    </section>
  </main>
</template>

<style scoped>
.wrap { max-width: 1100px; margin: 0 auto; padding: 26px 18px 40px; }

.head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}
.title { margin: 0; font-size: 28px; font-weight: 900; color: #0f172a; }
.sub { margin: 6px 0 0; color: #475569; }

.actions { display: flex; gap: 10px; flex-wrap: wrap; align-items: center; }

.select {
  display: grid;
  gap: 6px;
  font-size: 12px;
  color: #64748b;
}
select {
  height: 38px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  padding: 0 12px;
  background: #fff;
  color: #0f172a;
  font-weight: 700;
}

.uploadBtn {
  height: 38px;
  display: inline-flex;
  align-items: center;
  padding: 0 14px;
  border-radius: 12px;
  background: #1d4ed8;
  color: #fff;
  font-weight: 800;
  cursor: pointer;
}
.uploadBtn input { display: none; }

.card {
  background: rgba(255,255,255,0.75);
  border: 1px solid rgba(15, 23, 42, 0.10);
  border-radius: 16px;
  padding: 10px;
}

.empty { padding: 18px; color: #475569; font-weight: 600; }

.list { display: grid; gap: 8px; }

.row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 12px;
  border-radius: 14px;
  background: rgba(255,255,255,0.7);
  border: 1px solid rgba(15, 23, 42, 0.08);
  flex-wrap: wrap;
}

.meta { min-width: 280px; }
.name { font-weight: 900; color: #0f172a; }
.info { margin-top: 4px; color: #64748b; font-size: 12px; display: flex; gap: 6px; flex-wrap: wrap; }

.renameInput {
  width: min(520px, 70vw);
  height: 36px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.14);
  padding: 0 12px;
  font-weight: 800;
}

.btns { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }

.btn {
  height: 36px;
  padding: 0 12px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #fff;
  font-weight: 800;
  cursor: pointer;
}
.btn.ghost { background: transparent; }
.btn.danger {
  border-color: rgba(185, 28, 28, 0.25);
  color: #b91c1c;
  background: rgba(185, 28, 28, 0.06);
}

.note { margin-top: 12px; color: #64748b; font-size: 13px; }
</style>