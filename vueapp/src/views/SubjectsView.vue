<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import { useSubjectsStore } from "../store/subjectsStore";
import { useFilesStore } from "../store/filesStore";

const router = useRouter();
const subjectsStore = useSubjectsStore();
const filesStore = useFilesStore();

const newName = ref("");

const renameId = ref<string | null>(null);
const renameValue = ref("");

const sorted = computed(() =>
  [...subjectsStore.subjects].sort((a, b) => a.name.localeCompare(b.name))
);

function add() {
  const s = subjectsStore.addSubject(newName.value);
  if (!s) return;
  newName.value = "";
}

function startRename(id: string, current: string) {
  renameId.value = id;
  renameValue.value = current;
}

function saveRename() {
  if (!renameId.value) return;
  subjectsStore.renameSubject(renameId.value, renameValue.value);
  renameId.value = null;
  renameValue.value = "";
}

function cancelRename() {
  renameId.value = null;
  renameValue.value = "";
}

function removeSubject(id: string) {
  // Also unlink files from this subject (keeps files, removes subject link)
  for (const f of filesStore.filesForSubject(id)) {
    filesStore.setFileSubject(f.id, undefined);
  }
  subjectsStore.removeSubject(id);
}

function openSubject(id: string) {
  router.push(`/subjects/${id}`);
}
</script>

<template>
  <main class="page">
    <section class="wrap">
      <header class="head">
        <div>
          <h1 class="title">Subjects</h1>
          <p class="sub">Create subjects to keep your course content organised.</p>
        </div>

        <div class="adder">
          <input
            v-model="newName"
            class="input"
            placeholder="e.g., COMP2230 Algorithms"
            @keyup.enter="add"
          />
          <button class="btn primary" @click="add">Add</button>
        </div>
      </header>

      <section class="card">
        <div v-if="sorted.length === 0" class="empty">
          No subjects yet. Add one above to get started.
        </div>

        <div v-else class="grid">
          <div v-for="s in sorted" :key="s.id" class="subject">
            <div class="top">
              <div class="name">
                <template v-if="renameId === s.id">
                  <input v-model="renameValue" class="renameInput" />
                </template>
                <template v-else>
                  {{ s.name }}
                </template>
              </div>
              <div class="count">
                {{ filesStore.filesForSubject(s.id).length }} files
              </div>
            </div>

            <div class="actions">
              <button class="btn" @click="openSubject(s.id)">Open</button>

              <template v-if="renameId === s.id">
                <button class="btn" @click="saveRename">Save</button>
                <button class="btn ghost" @click="cancelRename">Cancel</button>
              </template>
              <template v-else>
                <button class="btn ghost" @click="startRename(s.id, s.name)">Rename</button>
              </template>

              <button class="btn danger" @click="removeSubject(s.id)">Delete</button>
            </div>
          </div>
        </div>
      </section>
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

.adder { display: flex; gap: 10px; flex-wrap: wrap; align-items: center; }
.input {
  width: min(420px, 80vw);
  height: 40px;
  border-radius: 14px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  padding: 0 14px;
  font-weight: 800;
}

.card {
  background: rgba(255,255,255,0.75);
  border: 1px solid rgba(15, 23, 42, 0.10);
  border-radius: 16px;
  padding: 12px;
}
.empty { padding: 18px; color: #475569; font-weight: 600; }

.grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
@media (max-width: 780px) { .grid { grid-template-columns: 1fr; } }

.subject {
  border-radius: 16px;
  padding: 14px;
  background: rgba(255,255,255,0.7);
  border: 1px solid rgba(15, 23, 42, 0.08);
}

.top { display: flex; justify-content: space-between; gap: 12px; align-items: center; flex-wrap: wrap; }
.name { font-weight: 900; color: #0f172a; }
.count { color: #64748b; font-weight: 700; font-size: 12px; }

.renameInput {
  width: min(520px, 70vw);
  height: 36px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.14);
  padding: 0 12px;
  font-weight: 800;
}

.actions { display: flex; gap: 8px; margin-top: 12px; flex-wrap: wrap; }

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
.btn.primary { background: #1d4ed8; color: #fff; border-color: transparent; }
.btn.danger {
  border-color: rgba(185, 28, 28, 0.25);
  color: #b91c1c;
  background: rgba(185, 28, 28, 0.06);
}
</style>