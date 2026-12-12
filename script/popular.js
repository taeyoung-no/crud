import http from 'k6/http'

const BASE = __ENV.BASE_URL || 'http://localhost:8080'

export const options = {
  scenarios: {
    popular: {
      executor: 'constant-arrival-rate',
      rate: 100,
      timeUnit: '1s',
      duration: '30s',
      preAllocatedVUs: 1000,
      maxVUs: 1000,
    },
  },
}

export default function () {
  http.get(`${BASE}/api/posts/popular`)
}
