<script setup lang="ts">
import { computed, onMounted, ref, toRef, watch } from "vue";
import { useStore } from "../store/store";
import CourseFileView from "../views/CourseFileView.vue";
import type { Course } from "../types/General.types";

const store = useStore();

const selectedCourse = ref<Course>();

const userCourses = computed(() => {
  return store.dashConfig?.courseList || [];
});

function selectCourse(course: any) {
  selectedCourse.value = course;
}
</script>
<template>
  <div v-if="userCourses != undefined">
    <div class="row">
      <div v-for="course in userCourses" class="col">
        <div
          class="card p-2 m-2"
          v-on:click="selectCourse(course)"
          style="cursor: pointer"
        >
          <h3>{{ course.course_code }}</h3>
        </div>
      </div>
    </div>
    <div v-if="selectedCourse != undefined">
      <CourseFileView :updateTableTrigger="false" :course="selectedCourse" />
    </div>
  </div>
</template>
