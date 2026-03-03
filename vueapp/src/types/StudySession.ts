export interface StudySession {
  id: number;
  userId: number;
  name: string;
  notes?: string;
  sessionDate: string;       // ISO yyyy-mm-dd
  startTime?: string;        // HH:mm:ss or HH:mm
  durationMinutes?: number;
  subjects: string[];
  isTemplate: boolean;
  templateSourceId?: number | null;
}