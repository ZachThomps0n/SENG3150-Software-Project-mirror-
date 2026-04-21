<script setup lang="ts">
import { computed, onMounted, ref, toRef, watch } from "vue";
import FilesTable from "../components/FilesTable.vue";
import { useStore } from "../store/store";
import axios from "axios";
import type { Content } from "../types/FileTypes";
import type { Course } from "../types/General.types";

const props = defineProps<{
  updateTableTrigger: boolean;
  course: Course;
}>();

const store = useStore();

const emit = defineEmits(["back"]);

const userCourses = computed(() => {
  return store.dashConfig?.courseList || [];
});

const trigger = ref<boolean>(false);

const usersContent = ref<Content[]>();
const courseContent = ref<Content[]>();

const server = computed(() => {
  return store.server;
});

onMounted(() => {
  getAllUserFiles();
  getAllCourseFiles();
});

watch(trigger, () => {
  getAllUserFiles();
  getAllCourseFiles();
});

async function getAllUserFiles() {
  try {
    const requestData = {
      id: 1,
    };

    const response = await axios.get(server.value + "/allUserFiles", {
      params: requestData,
    });

    usersContent.value = response.data.usersContent;
  } catch (e) {
    console.log(e);
  }
}

async function getAllCourseFiles() {
  try {
    const requestData = {
      id: props.course.course_id,
    };

    const response = await axios.get(server.value + "/allCourseFiles", {
      params: requestData,
    });

    courseContent.value = response.data.courseContent;
  } catch (e) {
    console.log(e);
  }
}

const userID = computed(() => {
  return store.userID;
});

const userFilesByCourse = computed(() => {
  const groups: Record<number, any[]> = {};

  userCourses.value.forEach((course: any) => {
    groups[course.course_id] = [];
  });

  if (usersContent.value == undefined) return groups;

  usersContent.value.forEach((file: any) => {
    groups[file.course.course_id]?.push(file);
  });

  return groups;
});

const courseFiles = computed(() => {
  const groups: Record<number, any[]> = {};

  userCourses.value.forEach((course: any) => {
    groups[course.course_id] = [];
  });

  courseContent.value?.forEach((file: any) => {
    groups[file.course.course_id]?.push(file);
  });

  return groups;
});

function back() {
  emit("back");
}

function triggerUpdate() {
  trigger.value = !trigger.value;
}
</script>

<template>
  <div v-if="userCourses.length > 0">
    <main class="page">
      <section class="wrap">
        <header
          class="head row"
          style="background: rgba(11, 58, 138, 0.71); border: none"
        >
          <div class="col-10">
            <h1 class="title">
              My Personal Notes Files for {{ course.course_code }}
            </h1>
            <p class="sub">
              Upload and manage your study files (PDFs, images, notes).
            </p>
          </div>
          <div class="col pb-2">
            <button class="btn-ghost small" @click="back">Back</button>
          </div>
        </header>

        <!-- <div v-for="course in userCourses"> -->
        <!-- To be pulled from Canvas API -->
        <section class="head" style="color: white">
          <h4>Course Files - {{ course.course_code }}</h4>
        </section>
        <FilesTable
          fileType="course"
          :courseID="course.course_id"
          :userID="userID"
          :files="courseFiles[course.course_id] || []"
        />
        <section class="head pt-2" style="color: white">
          <h4>Personal Files - {{ course.course_code }}</h4>
        </section>
        <FilesTable
          fileType="user"
          :courseID="course.course_id"
          :userID="userID"
          :files="userFilesByCourse[course.course_id] || []"
          @updateTabbleTrigger="triggerUpdate"
        />
        <!-- </div> -->
      </section>
    </main>
  </div>
</template>

<style scoped>
.wrap {
  max-width: 1100px;
  margin: 0 auto;
  padding: 26px 18px 40px;
}

.head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.title {
  margin: 0;
  font-size: 28px;
  font-weight: 900;
  color: #fff;
}

.sub {
  margin: 6px 0 0;
  color: rgba(255, 255, 255, 0.85);
}

/* ---------- Actions ---------- */
.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

/* ---------- Select ---------- */
.select {
  display: grid;
  gap: 6px;
  font-size: 12px;
  color: #fff;
}

select {
  height: 38px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: 0 12px;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  font-weight: 700;
}

/* ---------- Upload Button ---------- */
.uploadBtn {
  height: 38px;
  display: inline-flex;
  align-items: center;
  padding: 0 14px;
  border-radius: 12px;
  background: #ffffff;
  color: #0b3a8a;
  font-weight: 800;
  cursor: pointer;
}

.uploadBtn input {
  display: none;
}

/* ---------- Card ---------- */
.card {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px);
  border-radius: 16px;
}

/* ---------- Empty ---------- */
.empty {
  padding: 18px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 600;
}

/* ---------- List ---------- */
.list {
  display: grid;
  gap: 8px;
}

/* ---------- File Row ---------- */
.row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
  flex-wrap: wrap;
  color: #fff;
}

/* ---------- Text ---------- */
.meta {
  min-width: 280px;
}

.name {
  font-weight: 900;
  color: #fff;
}

.info {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.75);
  font-size: 12px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

/* ---------- Input ---------- */
.renameInput {
  width: min(520px, 70vw);
  height: 36px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: 0 12px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}

/* ---------- Buttons ---------- */
.btns {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.btn {
  height: 36px;
  padding: 0 12px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  font-weight: 800;
  cursor: pointer;
}

.btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.btn.ghost {
  background: transparent;
}

.btn.danger {
  border-color: rgba(185, 28, 28, 0.4);
  color: #fecaca;
  background: rgba(185, 28, 28, 0.2);
}

/* ---------- Footer note ---------- */
.note {
  margin-top: 12px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
}
</style>