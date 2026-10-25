import http from "k6/http";
import { check, sleep } from "k6";

const BASE_URL = "http://localhost:8080";
const BASE = `${BASE_URL}/api/study-sessions`;
const USER_ID = 1;
const COURSE_ID = 2;
const SCALE = 1;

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

const ramp = (peak) => [
  { duration: "30s", target: Math.ceil(peak * SCALE) },
  { duration: "2m", target: Math.ceil(peak * SCALE) },
  { duration: "30s", target: 0 },
];

export const options = {
  scenarios: {
    steadyStudySessionPaths: {
      executor: "ramping-vus",
      exec: "valid_session_creation_and_updating",
      stages: ramp(16),
    },
    StudySessionPaths: {
      executor: "ramping-vus",
      exec: "valid_session_creation_and_updating",
      stages: ramp(16),
    },
    // validation_paths: {
    //   executor: "ramping-vus",
    //   exec: "validationPaths",
    //   stages: ramp(4),
    // },
  },
  thresholds: {
    http_req_failed: ["rate < 0.01"],
    checks: ["rate > 0.99"],
    "http_req_duration{test:valid_post}": ["p(95) < 600"],
    "http_req_duration{test:valid_put}": ["p(95) < 600"],
    "http_req_duration{test:invalid_post}": ["p(95) < 200"],
    "http_req_duration{test:put_missing_user}": ["p(95) < 200"],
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
  try {
    body = created.json();
  } catch (e) {}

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
