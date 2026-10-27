import http from "k6/http";
import { browser } from "k6/browser";
import { check, fail } from "k6";
import { setAuth } from "./auth.js";

const FRONTEND_URL = "http://localhost:5173";
const API_URL = "http://localhost:8080";
const USER_ID = 1;

const corsHeaders = {
  "access-control-allow-origin": FRONTEND_URL,
  "access-control-allow-methods": "GET,POST,PUT,DELETE,OPTIONS",
  "access-control-allow-headers": "authorization,content-type",
  "access-control-max-age": "600",
};

export const options = {
  scenarios: {
    // createStudySession: {
    //   executor: "per-vu-iterations",
    //   vus: 5, // Limit for My Laptop
    //   iterations: 1,
    //   options: { browser: { type: "chromium" } },
    // },
    createStudySession: {
      executor: "ramping-vus",
      startVUs: 2,
      stages: [
        { duration: "20s", target: 1 },
        { duration: "40s", target: 3 },
        { duration: "120s", target: 3 },
        { duration: "20s", target: 2 },
      ],
      gracefulRampDown: "30s",
      options: { browser: { type: "chromium" } },
    },
  },
  thresholds: {
    checks: ["rate>0.99"],
  },
};

export function setup() {
  const res = http.post(`${API_URL}/loadtest/token?userId=${USER_ID}`, null, {
    tags: { test: "auth" },
  });
  if (res.status !== 200) {
    fail(`token request failed: ${res.status} ${res.body}`);
  }
  console.log(res);
  return { token: res.body.trim() };
}

export default async function (data) {
  const context = await browser.newContext();
  await setAuth(context, FRONTEND_URL, data.token, USER_ID);
  const page = await context.newPage();

  // stub the AI call
  await page.route(/\/api\/generate-session-suggestion/, async (route) => {
    const method = route.request().method();

    if (method === "OPTIONS") {
      await route.fulfill({ status: 204, headers: corsHeaders });
      return;
    }

    await route.fulfill({
      status: 200,
      contentType: "application/json",
      headers: corsHeaders,
      body: JSON.stringify({
        sessionItems: [
          {
            activity: "Practice questions",
            duration: 30,
            key: "SENG3150/week3.pdf",
            fileName: "week3.pdf",
          },
          {
            activity: "Review mistakes",
            duration: 20,
            key: null,
            fileName: null,
          },
        ],
      }),
    });
  });

  const title = `k6-e2e-tewst-${__VU}_${__ITER}-${Date.now()}`; // Custom title for cleanup
  try {
    await page.goto(`${FRONTEND_URL}/sessions/new`, {
      waitUntil: "domcontentloaded",
    });

    await page
      .locator('[data-cy="course-select"]')
      .selectOption({ label: "SENG3150" });
    await page.locator('[data-cy="use-ai-suggestions"]').click();

    await page.getByText("Suggested plan").waitFor();

    await page.locator('[data-cy="edit-draft-plans"]').click();

    await page.locator('[data-cy="session-title"]').fill(title);
    await page.locator('[data-cy="save-as-plan-toggle"]').click();
    const planResponse = page.waitForResponse(
      (res) =>
        res.request().method() === "POST" &&
        res.url().includes("/save-as-plan"),
    );
    await page.locator('[data-cy="save-session"]').click();
    await planResponse;

    await page.getByText("Session saved.").waitFor();
    const saved = await page.getByText("Session saved.").isVisible();
    check(saved, { "session saved message visible": (v) => v === true });
  } finally {
    // Perform clean up so db isn't filled up
    try {
      const auth = { headers: { Authorization: `Bearer ${data.token}` } };

      const sessions = http
        .get(`${API_URL}/api/study-sessions?userId=${USER_ID}`, auth)
        .json();

      const createdSession = sessions.find((s) => s.title === title);

      const plans = http
        .get(`${API_URL}/api/plans?userId=${USER_ID}`, auth)
        .json();
      const createdPlan = plans.find((p) => p.title === title);

      if (createdPlan) {
        http.del(
          `${API_URL}/api/plans/${createdPlan.planId}?userId=${USER_ID}`,
          null,
          auth,
        );
      }
      if (createdSession) {
        http.del(
          `${API_URL}/api/study-sessions/${createdSession.sessionId}?userId=${USER_ID}`,
          null,
          auth,
        );
      }
    } finally {
      await page.close();
      await context.close();
    }
  }
}
