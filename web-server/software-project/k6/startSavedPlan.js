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
    startSavedPlan: {
      executor: "per-vu-iterations",
      vus: 5, // Limit for My Laptop
      iterations: 1,
      options: { browser: { type: "chromium" } },
    },
    createStudySession: {
      executor: "ramping-vus",
      startVUs: 1,
      stages: [
        { duration: "20s", target: 1 },
        { duration: "40s", target: 3 },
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

  try {
    await page.goto(`${FRONTEND_URL}/dashboard`, {
      waitUntil: "domcontentloaded",
    });

    await page.locator('[data-cy="open_plan_1').click();

    await page.locator('data-cy="start-plan-session"').click();

    await page.locator('data-cy="start-focus-mode"'.click());
  } finally {
    await page.close();
    await context.close();
  }
}
