import { defineStore } from "pinia";

export type Subject = {
  id: string;
  name: string;
  createdAt: string; // ISO
};

type State = {
  subjects: Subject[];
};

const STORAGE_KEY = "studybuddy_subjects_v1";

function loadFromStorage(): Subject[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as Subject[]) : [];
  } catch {
    return [];
  }
}

function saveToStorage(subjects: Subject[]) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(subjects));
}

function uid() {
  return crypto?.randomUUID?.() ?? `sub_${Date.now()}_${Math.random().toString(16).slice(2)}`;
}

export const useSubjectsStore = defineStore("subjects", {
  state: (): State => ({
    subjects: loadFromStorage(),
  }),

  getters: {
    byId: (state) => (id: string) => state.subjects.find((s) => s.id === id),
  },

  actions: {
    persist() {
      saveToStorage(this.subjects);
    },

    addSubject(name: string) {
      const subject: Subject = {
        id: uid(),
        name: name.trim(),
        createdAt: new Date().toISOString(),
      };
      if (!subject.name) return null;
      this.subjects.unshift(subject);
      this.persist();
      return subject;
    },

    renameSubject(id: string, newName: string) {
      const s = this.subjects.find((x) => x.id === id);
      if (!s) return;
      s.name = newName.trim() || s.name;
      this.persist();
    },

    removeSubject(id: string) {
      this.subjects = this.subjects.filter((s) => s.id !== id);
      this.persist();
    },

    clearAll() {
      this.subjects = [];
      this.persist();
    },
  },
});