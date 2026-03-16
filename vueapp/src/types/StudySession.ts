export interface StudySession {
  id: number;
  userId: number;
  name: string;
  courseCode: string;
  notes?: string;
  sessionDate: string;
  startTime?: string | null;
  endTime?: string | null;
  durationMinutes?: number | null;
  focusMinutes?: number | null;
  breakMinutes?: number | null;
  subjects: string[];
  isTemplate: boolean;
  templateSourceId?: number | null;
}