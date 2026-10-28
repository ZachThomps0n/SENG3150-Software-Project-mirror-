import http from "k6/http";
import { check, fail } from "k6";

const BASE_URL = "http://localhost:8080";
const BASE = `${BASE_URL}/api/study-sessions`;
const USER_ID = 1;
const PLAN_TITLE = __ENV.PLAN_TITLE || "";

let token;

const thresholdRamp = () => [
  { duration: "2m", target: 50 },
  { duration: "2m", target: 50 },
  { duration: "1m", target: 100 },
  { duration: "3m", target: 100 },
  { duration: "1m", target: 125 },
  { duration: "3m", target: 125 },
  { duration: "1m", target: 150 },
  { duration: "3m", target: 150 },
  { duration: "1m", target: 175 },
  { duration: "3m", target: 175 },
  { duration: "1m", target: 200 },
  { duration: "3m", target: 200 },
  { duration: "1m", target: 225 },
  { duration: "3m", target: 225 },
  { duration: "1m", target: 250 },
  { duration: "3m", target: 250 },
  { duration: "1m", target: 0 },
];

export const options = {
  scenarios: {
    dashboardToSavedPlan: {
      executor: "ramping-arrival-rate",
      exec: "dashboardToPlan",
      startRate: 0,
      timeUnit: "1s",
      preAllocatedVUs: 100,
      maxVUs: 4000,
      stages: thresholdRamp(),
    },
  },
  thresholds: {
    http_req_failed: ["rate < 0.01"],
    checks: ["rate > 0.99"],
    "http_req_duration{journey:dash}": ["p(95) < 600"],
    "http_req_duration{journey:plan_detail}": ["p(95) < 600"],
  },
};

export function setup() {
  const tokRes = http.post(
    `${BASE_URL}/loadtest/token?userId=${USER_ID}`,
    null,
    {
      tags: { test: "auth" },
    },
  );

  if (tokRes.status !== 200)
    throw new Error(`Auth/setup failed (${tokRes.status}): ${tokRes.body}`);

  const token = tokRes.body.trim();

  const plansRes = http.get(`${BASE_URL}/api/plans?userId=${USER_ID}`, {
    headers: { Authorization: `Bearer ${token}` },
    tags: { test: "setup" },
  });

  if (plansRes.status != 200) fail(`plan list failed: ${plansRes.status}`);

  const plans = plansRes.json();

  if (plans.length === 0) {
    fail(`No saved plans for user - ${USER_ID}`);
  }

  const plan = PLAN_TITLE
    ? plans.find((plan) => plan.title === PLAN_TITLE)
    : plans[0];

  if (plan == undefined) {
    fail(`Saved plan not found`);
  }

  return { token, planId: plan.planId };
}

export function dashboardToPlan(data) {
  const dashboardParams = {
    headers: { Authorization: `Bearer ${data.token}` },
    tags: { journey: "dash" },
  };

  const sessionsRes = http.get(`${BASE}?userId=${USER_ID}`, dashboardParams);

  check(sessionsRes, {
    "dashboard sessions 200": (res) => res.status == 200,
  });

  const plansRes = http.get(
    `${BASE_URL}/api/plans?userId=${USER_ID}`,
    dashboardParams,
  );

  check(plansRes, {
    "dashboard plans 200": (res) => res.status == 200,
  });

  const planParams = {
    headers: { Authorization: `Bearer ${data.token}` },
    tags: { journey: "plan_detail" },
  };

  const planRes = http.get(
    `${BASE_URL}/api/plans/${data.planId}?userId=${USER_ID}`,
    planParams,
  );

  check(planRes, {
    "plan detail 200": (res) => res.status === 200,
  });

  const activitiesRes = http.get(
    `${BASE_URL}/api/plan-activities?planId=${data.planId}`,
    planParams,
  );

  check(activitiesRes, {
    "plan activities 200": (res) => res.status === 200,
  });

  if (planRes.status === 200) {
    check(planRes.json(), {
      "plan id matches": (body) => body && body.planId === data.planId,
    });
  }

  if (activitiesRes.status === 200) {
    check(activitiesRes.json(), {
      "activities are not empty": (body) => Array.isArray(body),
    });
  }
}
