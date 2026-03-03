<template>
  <form class="study-session-form" @submit.prevent="onSubmit">
    <div>
      <label>Session Name *</label>
      <input v-model="form.name" required />
    </div>

    <div>
      <label>Date *</label>
      <input type="date" v-model="form.sessionDate" required />
    </div>

    <div>
      <label>Start Time</label>
      <input type="time" v-model="form.startTime" />
    </div>

    <div>
      <label>Duration (minutes)</label>
      <input type="number" v-model.number="form.durationMinutes" min="0" />
    </div>

    <div>
      <label>Subjects (comma separated)</label>
      <input v-model="subjectsInput" placeholder="Math, Physics, ..." />
    </div>

    <div>
      <label>Notes</label>
      <textarea v-model="form.notes" />
    </div>

    <div class="form-actions">
      <label>
        <input type="checkbox" v-model="form.saveAsTemplate" />
        Save this as a reusable template
      </label>
    </div>

    <button type="submit">{{ isEditMode ? "Save Changes" : "Create Session" }}</button>
  </form>
</template>

<script setup lang="ts">
import { computed, ref, watch } from "vue";

interface FormData {
  userId: number;
  name: string;
  notes?: string;
  sessionDate: string;
  startTime?: string;
  durationMinutes?: number | null;
  subjects: string[];
  saveAsTemplate?: boolean;
}

const props = defineProps<{
  userId: number;
  initialData?: Partial<FormData>;
}>();

const emit = defineEmits<{
  (e: "submit", payload: FormData): void;
}>();

const isEditMode = computed(() => !!props.initialData);

const form = ref<FormData>({
  userId: props.userId,
  name: props.initialData?.name ?? "",
  notes: props.initialData?.notes ?? "",
  sessionDate: props.initialData?.sessionDate ?? new Date().toISOString().slice(0, 10),
  startTime: props.initialData?.startTime,
  durationMinutes: props.initialData?.durationMinutes ?? null,
  subjects: props.initialData?.subjects ?? [],
  saveAsTemplate: false,
});

const subjectsInput = ref(form.value.subjects.join(", "));

watch(subjectsInput, (val) => {
  form.value.subjects = val
    .split(",")
    .map((s) => s.trim())
    .filter((s) => s.length > 0);
});

function onSubmit() {
  emit("submit", { ...form.value });
}
</script>

<style scoped>
.study-session-form {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-width: 480px;
}

.study-session-form label {
  font-weight: 600;
  display: block;
  margin-bottom: 0.25rem;
}

.study-session-form input,
.study-session-form textarea {
  width: 100%;
  padding: 0.35rem 0.5rem;
}

.form-actions {
  margin-top: 0.5rem;
}
</style>