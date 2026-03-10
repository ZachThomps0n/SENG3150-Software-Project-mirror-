import type { Course } from "./General.types";

export interface UsersContent {
  fileName: string;
  fileSize: number;
  s3Key: string;
  createdAt: Date;
  course: Course;
}
