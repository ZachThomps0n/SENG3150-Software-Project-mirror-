<script setup lang="ts">
import { computed, onMounted, ref, toRefs, watch } from "vue";
import { useStore } from "../store/store";
import axios from "axios";
import type { Course } from "../types/General.types";

type Energy = "Low" | "Medium" | "High";

type ActivityKey =
  | "Read/skim notes"
  | "Summarise notes"
  | "Flashcards"
  | "Review mistakes"
  | "Practice questions"
  | "Watch lecture/video"
  | "Assignment tasks"
  | "Break/reset";

type PlanItem = {
  activity: ActivityKey;
  duration: number;
  notes?: string;
  key: string | null;
  fileName: string | null;
  suggesstedDate?: Date | null;
};

const props = defineProps<{
  course: Course;
  energy: string;
  duration: number;
  goal: string;
}>();

const localCourse = ref<Course>(props.course);
const localEnergy = ref<string>(props.energy);
const localDuration = ref<number>(props.duration);
const localGoal = ref<string>(props.goal);

const emit = defineEmits(["editDraft"]);

onMounted(() => {
  if (
    localCourse != undefined &&
    localDuration != undefined &&
    localEnergy != undefined &&
    localGoal != undefined
  ) {
    generate();
  }
});

const store = useStore();

const userCourses = computed(() => {
  return store.dashConfig.courseList;
});

const userId = computed(() => {
  return store.userID;
});

// watch(
//   userCourses,
//   (courses) => {
//     if (courses.length > 0 && !localCourse.value) {
//       localCourse.value = props.localCourse;
//     }
//   },
//   { immediate: true },
// );

const suggestion = ref<PlanItem[]>([]);
const generated = ref<Boolean>(false);
const loading = ref<Boolean>(false);

const server = store.server;
const presignedURL = ref<string>();

const totalMinutes = computed(() => {
  if (suggestion.value == null || suggestion.value == undefined) return 0;

  var totalTime = 0;
  suggestion.value.forEach((activity: PlanItem) => {
    totalTime += activity.duration;
  });

  return totalTime;
});

async function retrieveSignedURL(key: string, fileName: string) {
  const parameters = {
    fileName: fileName,
    key: key,
  };
  //Need to check against both courser and user content
  const response = await axios.get(server + "/retrieveUnkownFileType", {
    params: parameters,
  });
  presignedURL.value = response.data.presignedURL;
  downloadFile(fileName);
}

async function downloadFile(fileName: string) {
  try {
    if (presignedURL.value == undefined) return;

    const response = await axios.get(presignedURL.value, {
      responseType: "blob",
    });

    const blob = new Blob([response.data], {
      type: "application/pdf",
    });

    const url = window.URL.createObjectURL(blob);

    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", fileName);
    document.body.appendChild(link);
    link.click();

    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (e) {
    console.log("Download failed", e);
  }
}

async function aiBuildSuggestion() {
  //Map with actual values
  const parameters = {
    courseId: localCourse.value.course_id,
    userId: userId.value,
    duration: localDuration.value,
    energy: localEnergy.value,
    goal: localGoal.value, //Add some data validation for SQL Injection, etc.
  };

  const response = await axios.post(
    store.server + "/generate-session-suggestion",
    parameters,
  );

  suggestion.value = response.data.sessionItems;
  generated.value = true;
  loading.value = false;
}

function generate() {
  loading.value = true;
  // aiBuildSuggestion();

  //TEMP Stud reduce token use

  suggestion.value = [
    {
      activity: "Read/skim notes",
      duration: 10,
      fileName: "lecture08slides_(1).pdf",
      key: "9a3445a0-3f41-432f-a163-f886c7f6ec0d-1773214331_376__lecture08slides_(1).pdf",
      notes:
        "Quickly skim through to identify key topics and areas needing focus.",
      suggesstedDate: null,
    },
    {
      activity: "Summarise notes",
      duration: 15,
      fileName: "lecture08slides_(1).pdf",
      key: "9a3445a0-3f41-432f-a163-f886c7f6ec0d-1773214331_376__lecture08slides_(1).pdf",
      notes:
        "Condense the main points into concise summaries for easier review.",
      suggesstedDate: null,
    },
    {
      activity: "Flashcards",
      duration: 10,
      fileName: "lecture08slides_(1).pdf",
      key: "9a3445a0-3f41-432f-a163-f886c7f6ec0d-1773214331_376__lecture08slides_(1).pdf",
      notes: "Create flashcards for important concepts to reinforce learning.",
      suggesstedDate: null,
    },
    {
      activity: "Practice questions",
      duration: 15,
      fileName: "lecture08slides_(1).pdf",
      key: "9a3445a0-3f41-432f-a163-f886c7f6ec0d-1773214331_376__lecture08slides_(1).pdf",
      notes: "Answer key questions from the material to test comprehension.",
      suggesstedDate: null,
    },
    {
      activity: "Break/reset",
      duration: 10,
      fileName: "lecture08slides_(1).pdf",
      key: "9a3445a0-3f41-432f-a163-f886c7f6ec0d-1773214331_376__lecture08slides_(1).pdf",
      notes: "Take a short break to recharge.",
      suggesstedDate: null,
    },
  ];
  generated.value = true;
  loading.value = false;
}

function editDraft() {
  emit("editDraft", suggestion.value, localCourse.value.course_id);
}
</script>

<template>
  <main class="page suggestions">
    <header class="header">
      <h1>AI Suggestions</h1>
      <p class="sub">Generate a session structure — you can edit everything.</p>
    </header>

    <section class="card panel">
      <form @submit.prevent="generate">
        <div class="controls">
          <label class="field">
            <span>Duration (minutes)</span>
            <input type="number" v-model="localDuration" min="10" max="180" />
          </label>

          <label class="field">
            <span>Energy level</span>
            <select v-model="localEnergy">
              <option>Low</option>
              <option>Medium</option>
              <option>High</option>
            </select>
          </label>

          <label class="field" style="max-width: 250px">
            <span>Course</span>
            <select v-model="localCourse" required>
              <option v-for="course in userCourses" :value="course">
                {{ course.course_code }}
              </option>
            </select>
          </label>

          <label class="field grow">
            <span>Goal / output</span>
            <input
              v-model="localGoal"
              placeholder="e.g. Exam prep, Notes, Assignment"
            />
          </label>

          <button class="btn-primary" type="submit">Generate suggestion</button>
          <div v-if="loading" class="p-2">
            <h4>This may take some, please do not change pages</h4>
          </div>
        </div>
      </form>
    </section>
    <section v-if="generated" class="card panel">
      <div class="topRow">
        <h2>Suggested plan</h2>
        <div class="meta">
          Total: <strong>{{ totalMinutes }}</strong> mins
        </div>
      </div>

      <ol class="list">
        <li v-for="(item, idx) in suggestion" :key="idx" class="item">
          <div class="left">
            <div class="name">{{ item.activity }}</div>
            <div v-if="item.notes" class="note">{{ item.notes }}</div>
            <!-- Add download button for content suggested. -->
            <div v-if="item.key && item.fileName" class="note">
              <button
                class="btn-primary small"
                @click="retrieveSignedURL(item.key, item.fileName)"
              >
                Download suggested content
              </button>
            </div>
          </div>

          <div class="right">
            <span class="mins">{{ item.duration }}m</span>
          </div>
        </li>
      </ol>

      <div class="actions">
        <button class="btn-ghost" type="button" @click="generate">
          Regenerate
        </button>
        <button class="btn-primary" to="/session/edit" @click="editDraft">
          Edit draft Plan
        </button>
      </div>

      <p class="hint">
        You stay in control — apply this to your draft, then edit activities and
        times before Focus Mode.
      </p>
    </section>
  </main>
</template>

<style scoped>
.suggestions {
  color: #fff;
}

.header h1 {
  margin: 0 0 6px;
  color: #fff;
}

.sub {
  margin: 0 0 16px;
  opacity: 0.85;
}

.panel {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(8px);
  border-radius: 16px;
}

.controls {
  display: grid;
  grid-template-columns: 170px 160px 160px 1fr auto;
  gap: 12px;
  align-items: end;
}

@media (max-width: 900px) {
  .controls {
    grid-template-columns: 1fr;
  }
}

.field {
  display: grid;
  gap: 6px;
}

.field span {
  font-size: 13px;
  font-weight: 800;
  opacity: 0.9;
}

.field input,
.field select {
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  background: rgba(0, 0, 0, 0.16);
  color: #fff;
  padding: 10px 12px;
  outline: none;
}

.field input::placeholder {
  color: rgba(255, 255, 255, 0.6);
}

.grow {
  min-width: 0;
}

.btn-primary {
  background: #ffffff;
  color: #1e3a8a;
  border: none;
  border-radius: 12px;
  padding: 11px 14px;
  font-weight: 900;
  cursor: pointer;
}

.btn-primary:hover {
  background: #e5e7eb;
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 12px;
  padding: 11px 14px;
  cursor: pointer;
  font-weight: 800;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.28);
}

.topRow {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.meta {
  opacity: 0.9;
}

.list {
  margin: 0;
  padding-left: 18px;
  display: grid;
  gap: 10px;
}

.item {
  list-style: none;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.name {
  font-weight: 900;
}

.note {
  margin-top: 4px;
  font-size: 13px;
  opacity: 0.85;
}

.mins {
  font-weight: 900;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 14px;
  flex-wrap: wrap;
}

.hint {
  margin: 12px 0 0;
  font-size: 13px;
  opacity: 0.85;
}
</style>
