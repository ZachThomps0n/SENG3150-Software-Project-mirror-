export interface Course {
  course_id: number;
  course_code: string;
  semester: number;
  year: string;
}

export interface DashConfig {
  courseList: Course[];
}

export interface User {
  userId: number;
  firstName: string;
  lastName: string;
  email: string;
  token: string;
}
