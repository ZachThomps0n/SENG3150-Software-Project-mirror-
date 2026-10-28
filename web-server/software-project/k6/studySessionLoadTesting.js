import http from "k6/http";
import { check, sleep } from "k6";

const BASE_URL = "http://localhost:8080";
const BASE = `${BASE_URL}/api/study-sessions`;
const USER_ID = 1;
const COURSE_ID = 2;

const HEADERS = { "Content-Type": "application/json" };

let token;
// Get authorization token from profile endpoint just for load testing
const getToken = () => {
  if (!token) {
    const res = http.post(
      `${BASE_URL}/loadtest/token?userId=${USER_ID}`,
      null,
      { tags: { test: "auth" } },
    );

    if (res.status !== 200)
      throw new Error(`Token fetch failed (${res.status}): ${res.body}`);
    token = res.body;
  }
  return token;
};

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

// Toggle steady ramping and fixed rate based on what we are testing,
export const options = {
  scenarios: {
    steadyStudySessionPaths: {
      executor: "ramping-arrival-rate",
      exec: "valid_session_creation_and_updating",
      startRate: 0,
      timeUnit: "1s",
      preAllocatedVUs: 100,
      maxVUs: 4000,
      stages: thresholdRamp(),
    },
    fixedRate: {
      // Short burst of consistent load
      // Set as current safe load
      executor: "constant-arrival-rate",
      exec: "valid_session_creation_and_updating",
      rate: 300,
      timeUnit: "1s",
      duration: "5m",
      preAllocatedVUs: 100,
      maxVUs: 4000,
      gracefulStop: "30s",
    },
  },
  thresholds: {
    http_req_failed: ["rate < 0.01"],
    checks: ["rate > 0.99"],
    "http_req_duration{test:valid_post}": ["p(95) < 600"],
    "http_req_duration{test:valid_put}": ["p(95) < 600"],
  },
};

const tagged = (test, extra = {}) => ({
  headers: { ...HEADERS, Authorization: `Bearer ${getToken()}` },
  tags: { test },
  ...extra,
});

export function setup() {
  const res = http.get(`${BASE}?userId=${USER_ID}`, tagged("setup"));
  if (res.status !== 200)
    throw new Error(`Auth/setup failed (${res.status}): ${res.body}`);
}

// valid post create session and update session
export function valid_session_creation_and_updating(data) {
  const title = `k6 ${__VU}-${__ITER}`;

  const created = http.post(
    BASE,
    JSON.stringify({
      userId: USER_ID,
      courseId: COURSE_ID,
      title,
      totalMinutes: 30,
    }),
    tagged("valid_post"),
  );

  let body = null;
  body = created.json();

  const createdOk = check(created, {
    "valid POST: 200": (r) => r.status === 200,
    "valid POST: has sessionId": () => body && body.sessionId != null,
    "valid POST: title matches": () => body && body.title === title,
  });

  if (createdOk) {
    const updated = http.put(
      `${BASE}/${body.sessionId}`,
      JSON.stringify({
        userId: USER_ID,
        title: "New title",
        totalMinutes: 45,
      }),
      tagged("valid_put"),
    );

    const upBody = (() => {
      try {
        return updated.json();
      } catch (e) {
        return null;
      }
    })();
    // Check that the updated study session as all the new attributes
    check(updated, {
      "valid PUT: 200": (r) => r.status === 200,
      "valid PUT: sessionId matches": () =>
        upBody && upBody.sessionId === body.sessionId,
      "valid PUT: title updated": () => upBody && upBody.title === "New title",
      "valid PUT: totalMinutes updated": () =>
        upBody && upBody.totalMinutes === 45,
    });

    const deleted = http.del(
      `${BASE}/${body.sessionId}?userId=${USER_ID}`,
      null,
      tagged("cleanup"),
    );
    check(deleted, { "cleanup DELETE: 200": (r) => r.status === 200 });
  }
  sleep(1);
}
