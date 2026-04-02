<template>
  <form class="study-session-form" @submit.prevent="onSubmit">
    <div>
      <label>Session Name *</label>
      <input v-model="form.sessionName" required />
    </div>

    <!-- <div>
      <label>Course Code *</label>
      <input v-model="form.courseCode" required placeholder="COMP2230" />
    </div> -->

    <!-- <div>
      <label>Date *</label>
      <input type="date" v-model="form.sessionDate" required />
    </div> -->

    <div>
      <label>Start Time *</label>
      <input type="datetime-local" v-model="form.startTime" required />
    </div>

    <div>
      <label>End Time *</label>
      <input type="datetime-local" v-model="form.endTime"/>
    </div>
    <!-- <div>
      <label>Focus Time (minutes) *</label>
      <input
        type="number"
        v-model.number="form.focusMinutes"
        min="1"
        required
      />
    </div> -->

    <div>
      <label>Break Time (minutes) *</label>
      <input
        type="number"
        v-model.number="form.breakMinutes"
        min="0"
        required
      />
    </div>

    <!-- <div>
      <label>Subjects (comma separated)</label>
      <input v-model="subjectsInput" placeholder="Algorithms, Revision" />
    </div> -->

    <div>
      <label>Notes</label>
      <textarea v-model="form.notes" />
    </div>

    <!-- <div class="form-actions">
      <label>
        <input type="checkbox" v-model="form.saveAsTemplate" />
        Save this as a reusable template
      </label>
    </div> -->

    <button type="submit">
      {{ isEditMode ? "Save Changes" : "Create Session" }}
    </button>
  </form>
</template>

<script setup lang="ts">
import { computed, ref, watch } from "vue";

interface FormData {
  userId: number;
  sessionName: string;
  courseId: number;
  notes?: string;
  sessionDate: string;
  startTime?: string | null;
  endTime?: string | null;
  durationMinutes?: number | null;
  // focusMinutes?: number | null;
  breakMinutes?: number | null;
  // subjects: string[];
  // saveAsTemplate?: boolean;
}

const props = defineProps<{
  userId: number;
  initialData: Partial<FormData>;
}>();

const emit = defineEmits<{
  (e: "submit", payload: FormData): void;
}>();

const isEditMode = computed(() => !!props.initialData);

const form = ref<FormData>({
  userId: props.userId,
  sessionName: props.initialData?.sessionName ?? "",
  courseId: props.initialData?.courseId ?? -1,
  notes: props.initialData?.notes ?? "",
  sessionDate:
    props.initialData?.sessionDate ?? new Date().toISOString().slice(0, 10),
  startTime: props.initialData?.startTime ?? "",
  endTime: props.initialData?.endTime ?? "",
  durationMinutes: props.initialData?.durationMinutes ?? null,
  // focusMinutes: props.initialData?.focusMinutes ?? 25,
  breakMinutes: props.initialData?.breakMinutes ?? 5,
  // subjects: props.initialData?.subjects ?? [],
  // saveAsTemplate: props.initialData?.saveAsTemplate ?? false,
});

// const subjectsInput = ref(form.value.subjects.join(", "));

// watch(subjectsInput, (val) => {
//   form.value.subjects = val
//     .split(",")
//     .map((s) => s.trim())
//     .filter((s) => s.length > 0);
// });

function calcDuration(start?: string | null, end?: string | null) {
  if (!start || !end) return null;

  const startParts = start.split(":");
  const endParts = end.split(":");

  if (startParts.length < 2 || endParts.length < 2) {
    return null;
  }

  const sh = Number(startParts[0]);
  const sm = Number(startParts[1]);
  const eh = Number(endParts[0]);
  const em = Number(endParts[1]);

  if ([sh, sm, eh, em].some((n) => Number.isNaN(n))) {
    return null;
  }

  const duration = eh * 60 + em - (sh * 60 + sm);
  return duration > 0 ? duration : null;
}

function onSubmit() {
  form.value.durationMinutes = calcDuration(
    form.value.startTime,
    form.value.endTime,
  );

  emit("submit", { ...form.value });
}
</script>

<style scoped>
.study-session-form {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-width: 480px;
  color: black;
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
