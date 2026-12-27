import http from "k6/http";
import { check, sleep } from "k6";

// NFR-1 Load test: p95 latency < 500 ms under 20 concurrent virtual users
// Run: k6 run -e BASE_URL=http://localhost:8080 tests/load/k6-search.js
export const options = {
  vus: 20,
  duration: "30s",
  thresholds: {
    http_req_duration: ["p(95)<500"],
    http_req_failed: ["rate<0.01"],
  },
};

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";
const QUERIES = [
  "/api/titles?q=digital+circus",
  "/api/titles?genre=horror&genre=comedy&format=SERIES",
  "/api/titles?genre=sci-fi&sort=rating&page=0&size=20",
  "/api/titles?q=lackadasy",
  "/api/titles?format=SHORT&status=COMPLETED&sort=year",
  "/api/titles/discover",
];

export default function () {
  const path = QUERIES[Math.floor(Math.random() * QUERIES.length)];
  const res = http.get(`${BASE_URL}${path}`);
  check(res, {
    "status is 200": (r) => r.status === 200,
    "response time < 500ms": (r) => r.timings.duration < 500,
  });
  sleep(0.2);
}
