import http from 'k6/http';
import { sleep } from 'k6';

/**
 * Load Test for "List of all Incidents" API endpoint
 *
 * This script tests the performance of the /api/incidents endpoint by simulating multiple virtual users (VUs) sending
 * GET requests continuously for 30 seconds.
 */

// fallback host: use REMOTE_IP if present, else localhost
const remoteip = __ENV.REMOTE_IP || '127.0.0.1:8080';

// dynamically set thresholds based on environment
const isLocalExec = !__ENV.REMOTE_IP || __ENV.LOCAL_DOCKER === 'true';
const httpThreshold = isLocalExec
    ? ["p(95)<3000"]   // local: 95% requests < 3s (each request takes 2-3s per iteration)
    : ["p(95)<50000"]; // remote: 95% of requests < 50s (intentionally high to account for slow GitLab runners)

console.log(`Running k6 load test against: ${remoteip} | local=${isLocalExec} | threshold=${httpThreshold}`);

export let options = {
    discardResponseBody: true, // do not store the response body to save memory and improve performance
    vus: 3,
    duration: '30s',
    gracefulStop: '60s',

    thresholds: {
        http_req_duration: httpThreshold,
        http_req_failed: ['rate==0'],
    }
};

/**
 * Function that is executed by each virtual user (VU)
 */
export default function () {
    const res = http.get(`http://${remoteip}/api/incidents`);
    console.log('Response time was ' + String(res.timings.duration) + ' ms');
    sleep(1); // pause for 1 second to simulate realistic user behavior
}