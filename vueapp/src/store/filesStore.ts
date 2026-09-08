import { defineStore } from "pinia";

export type StudyFile = {
  id: string;
  name: string;
  size: number; // bytes
  type: string; // mime type
  uploadedAt: string; // ISO string
  subjectId?: string; // optional link to a subject
  dataUrl?: string; // optional: base64 preview (for PDFs/images)
};

type State = {
  files: StudyFile[];
};

const STORAGE_KEY = "studybuddy_files_v1";

function loadFromStorage(): StudyFile[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as StudyFile[]) : [];
  } catch {
    return [];
  }
}

function saveToStorage(files: StudyFile[]) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(files));
}

function uid() {
  return (
    crypto?.randomUUID?.() ??
    `file_${Date.now()}_${Math.random().toString(16).slice(2)}`
  );
}

export const useFilesStore = defineStore("files", {
  state: (): State => ({
    files: loadFromStorage(),
  }),

  getters: {
    recentFiles: (state) =>
      [...state.files]
        .sort(
          (a, b) =>
            new Date(b.uploadedAt).getTime() - new Date(a.uploadedAt).getTime(),
        )
        .slice(0, 5),

    filesForSubject: (state) => {
      return (subjectId: string) =>
        state.files.filter((f) => f.subjectId === subjectId);
    },
  },

  actions: {
    persist() {
      saveToStorage(this.files);
    },

    addFile(payload: Omit<StudyFile, "id" | "uploadedAt">) {
      const file: StudyFile = {
        ...payload,
        id: uid(),
        uploadedAt: new Date().toISOString(),
      };
      this.files.unshift(file);
      this.persist();
      return file;
    },

    removeFile(id: string) {
      this.files = this.files.filter((f) => f.id !== id);
      this.persist();
    },

    renameFile(id: string, newName: string) {
      const f = this.files.find((x) => x.id === id);
      if (!f) return;
      f.name = newName.trim() || f.name;
      this.persist();
    },

    setFileSubject(id: string, subjectId?: string) {
      const f = this.files.find((x) => x.id === id);
      if (!f) return;
      f.subjectId = subjectId || undefined;
      this.persist();
    },

    clearAll() {
      this.files = [];
      this.persist();
    },
  },
});
