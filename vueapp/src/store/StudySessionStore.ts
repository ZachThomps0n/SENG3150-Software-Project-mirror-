import { defineStore } from "pinia";
import type { StudySession } from "../types/StudySession";

interface StudySessionState {
  sessions: StudySession[];
  templates: StudySession[];
  loading: boolean;
  error: string | null;
}

const API_BASE = "/api/study-sessions";

export const useStudySessionsStore = defineStore("studySessions", {
  state: (): StudySessionState => ({
    sessions: [],
    templates: [],
    loading: false,
    error: null,
  }),

  actions: {
    async fetchSessions(userId: number) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}?userId=${userId}`);
        if (!res.ok) throw new Error("Failed to load sessions");
        this.sessions = await res.json();
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error loading sessions";
      } finally {
        this.loading = false;
      }
    },

    async fetchTemplates(userId: number) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/templates?userId=${userId}`);
        if (!res.ok) throw new Error("Failed to load templates");
        this.templates = await res.json();
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error loading templates";
      } finally {
        this.loading = false;
      }
    },

    async createSession(payload: {
      userId: number;
      name: string;
      courseCode: string;
      notes?: string;
      sessionDate: string;
      startTime?: string;
      endTime?: string;
      durationMinutes?: number;
      focusMinutes?: number;
      breakMinutes?: number;
      subjects: string[];
      saveAsTemplate?: boolean;
      templateSourceId?: number | null;
    }) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(API_BASE, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });

        if (!res.ok) {
          const text = await res.text();
          throw new Error(text || "Failed to create session");
        }

        const created: StudySession = await res.json();
        this.sessions.unshift(created);
        return created;
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error creating session";
        throw e;
      } finally {
        this.loading = false;
      }
    },

    async updateSession(
      sessionId: number,
      payload: {
        userId: number;
        name: string;
        courseCode: string;
        notes?: string;
        sessionDate: string;
        startTime?: string;
        endTime?: string;
        durationMinutes?: number;
        focusMinutes?: number;
        breakMinutes?: number;
        subjects: string[];
      },
    ) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/${sessionId}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });

        if (!res.ok) {
          const text = await res.text();
          throw new Error(text || "Failed to update session");
        }

        const updated: StudySession = await res.json();
        const idx = this.sessions.findIndex((s) => s.id === sessionId);
        if (idx !== -1) this.sessions[idx] = updated;
        return updated;
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error updating session";
        throw e;
      } finally {
        this.loading = false;
      }
    },

    async deleteSession(sessionId: number, userId: number) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/${sessionId}?userId=${userId}`, {
          method: "DELETE",
        });

        if (!res.ok) {
          const text = await res.text();
          throw new Error(text || "Failed to delete session");
        }

        this.sessions = this.sessions.filter((s) => s.id !== sessionId);
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error deleting session";
        throw e;
      } finally {
        this.loading = false;
      }
    },

    async createFromTemplate(payload: {
      templateId: number;
      userId: number;
      sessionDate: string;
      startTime?: string;
    }) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/from-template`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });

        if (!res.ok) {
          const text = await res.text();
          throw new Error(text || "Failed to create session from template");
        }

        const created: StudySession = await res.json();
        this.sessions.unshift(created);
        return created;
      } catch (e: unknown) {
        this.error =
          e instanceof Error ? e.message : "Error creating from template";
        throw e;
      } finally {
        this.loading = false;
      }
    },

    async saveAsTemplate(payload: {
      sessionId: number;
      userId: number;
      templateName?: string;
    }) {
      this.loading = true;
      this.error = null;
      try {
        const res = await fetch(`${API_BASE}/save-template`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });

        if (!res.ok) {
          const text = await res.text();
          throw new Error(text || "Failed to save template");
        }

        const template: StudySession = await res.json();
        this.templates.unshift(template);
        return template;
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error saving template";
        throw e;
      } finally {
        this.loading = false;
      }
    },

    async reuseSession(payload: {
      sourceSession: StudySession;
      userId: number;
      sessionDate: string;
      startTime?: string;
      endTime?: string;
    }) {
      this.loading = true;
      this.error = null;
      try {
        const created = await this.createSession({
          userId: payload.userId,
          name: payload.sourceSession.name,
          courseCode: payload.sourceSession.courseCode,
          notes: payload.sourceSession.notes,
          sessionDate: payload.sessionDate,
          startTime:
            payload.startTime ??
            payload.sourceSession.startTime ??
            undefined,
          endTime:
            payload.endTime ??
            payload.sourceSession.endTime ??
            undefined,
          durationMinutes: payload.sourceSession.durationMinutes ?? undefined,
          focusMinutes: payload.sourceSession.focusMinutes ?? undefined,
          breakMinutes: payload.sourceSession.breakMinutes ?? undefined,
          subjects: payload.sourceSession.subjects ?? [],
          templateSourceId: payload.sourceSession.id,
        });

        return created;
      } catch (e: unknown) {
        this.error = e instanceof Error ? e.message : "Error reusing session";
        throw e;
      } finally {
        this.loading = false;
      }
    },
  },
});