import http from 'k6/http';
import { sleep } from 'k6';

/**
 * Load Test for "List of all Incidents" API endpoint
 *
 * This script tests the performance of the /api/incidents endpoint by simulating multiple virtual users (VUs) sending
 * GET requests continuously for 30 seconds.
 *
 * Usage:
 * 1. Install k6: https://grafana.com/docs/k6/latest/set-up/install-k6/
 * 2. Verify Installation: k6 version
 * 3. Start ItsmBelegApplication (make sure it is running before the test)
 * 4. Change Directory into the `posttests` folder
 * 5. Run the load test
 *    5.1 Locally (without Docker):
 *        k6 run ./loadtest.js
 *    5.2 Inside a Docker container (Windows/Mac):
 *        - make sure Docker is running
 *        - run:
 *          docker run -it --rm `
 *              -e LOCAL_DOCKER=true `
 *              -e REMOTE_IP=host.docker.internal:8080
 *              -v ${PWD}:/posttests
 *              grafana/k6 run /posttests/loadtest.js
 */

/*
 * IMPORTANT: never hardcode production/staging IPs into the repository!
 * use environment variable instead; in CI/CD pipelines, you can set REMOTE_IP
 * fallback to localhost for local testing if REMOTE_IP is not set
 */
const remoteip = __ENV.REMOTE_IP || '127.0.0.1:8080';
// Todo: Expalin why this check

// decide thresholds based on environment in which load test is executed
const isLocalExec = !__ENV.REMOTE_IP || __ENV.LOCAL_DOCKER === 'true';
const httpThreshold = isLocalExec
    ? ["p(95)<3000"]   // local: 95% requests < 3s (each request takes 2-3s per iteration)
    : ["p(95)<50000"]; // remote: 95% of requests < 50s (intentionally high to account for slow GitLab runners)

// k6 test options
export let options = {
    discardResponseBody: true, // do not store the response body to save memory to improve performance
    executor: 'constant-vus',  // keeps a fixed number of VUs running (see: https://grafana.com/docs/k6/latest/using-k6/scenarios/executors)
    vus: 3,                    // number of virtual users
    duration: '30s',           // test duration (30 seconds as per assignment)
    gracefulStop: '60s',       // forced stop time (max time to let VUs finish)

    thresholds: {
        http_req_duration: httpThreshold // dynamically set based on environment
    }
};

/*
 * Default function executed by each virtual user (VU)
 */
export default function () {
    // make a GET request to the "list of all incidents" API endpoint (as per assignment)
    var res = http.get(`http://${remoteip}/api/incidents`);
    // log response time of request to the console
    console.log('Response time was ' + String(res.timings.duration) + ' ms');
    // optional: pause for 1 second to simulate realistic user behavior (remember to factor that into the final result)
    sleep(1);
}