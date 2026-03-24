import type { Course } from "./General.types";

export interface Content {
  fileName: string;
  fileSize: number;
  s3Key: string;
  createdAt: Date;
  course: Course;
}
