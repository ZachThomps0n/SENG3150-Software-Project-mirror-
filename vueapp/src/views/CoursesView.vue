<script setup lang="ts">
import { computed, ref } from "vue";
import { useStore } from "../store/store";
import CourseFileView from "../views/CourseFileView.vue";
import type { Course } from "../types/General.types";
import moment from "moment";

const store = useStore();

const selectedCourse = ref<Course>();

const userCourses = computed(() => {
  return store.dashConfig?.courseList || [];
});

function selectCourse(course: any) {
  selectedCourse.value = course;
}

function formatSemYear(course: Course) {
  const formattedYear = moment(course.year, "YYYY").format("YYYY");

  return `Semester ${course.semester} - ${formattedYear}`;
}
</script>
<template>
  <div>
    <div
      v-if="userCourses != undefined && selectedCourse == undefined"
      class="row"
    >
      <div v-for="course in userCourses" class="col">
        <div
          class="card p-2 m-2"
          v-on:click="selectCourse(course)"
          style="cursor: pointer"
        >
          <h3>{{ course.course_code }}</h3>
          <h4>{{ formatSemYear(course) }}</h4>
        </div>
      </div>
    </div>
    <div v-if="selectedCourse != undefined">
      <
      <CourseFileView
        :updateTableTrigger="false"
        :course="selectedCourse"
        @back="selectedCourse = undefined"
      />
    </div>
  </div>
</template>
