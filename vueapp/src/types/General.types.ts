export interface Course {
  course_id: number;
  course_code: string;
  semester: number;
  year: string;
}

export interface DashConfig {
  courseList: Course[];
}
