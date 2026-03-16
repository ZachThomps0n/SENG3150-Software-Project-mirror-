export interface StudySession {
  id: number;
  userId: number;
  name: string;
  courseCode: string;
  notes?: string;
  sessionDate: string; // ISO yyyy-mm-dd
  startTime?: string | null; // HH:mm:ss or HH:mm
  endTime?: string | null; // HH:mm:ss or HH:mm
  durationMinutes?: number | null;
  focusMinutes?: number | null;
  breakMinutes?: number | null;
  subjects: string[];
  isTemplate: boolean;
  templateSourceId?: number | null;
}