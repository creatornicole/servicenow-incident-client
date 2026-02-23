import http from 'k6/http';
import { Counter } from 'k6/metrics';
import { sleep, check as loadTestingCheck } from 'k6';
import { b64encode } from 'k6/encoding';

/**
 * Integration Tests
 */

/**
 * IMPORTANT: never hardcode production/staging IPs into the repository!
 * use environment variable instead; in CI/CD pipelines, you can set REMOTE_IP
 * fallback to localhost for local testing if REMOTE_IP is not set
 */

// determine host
// CI=true means: remote test in Gitlab -> Auth needed
const isCI = __ENV.CI === 'true';

// fallback host: use REMOTE_IP if present, else localhost
const remoteip = __ENV.REMOTE_IP || '127.0.0.1:8080';
const base_url = `http://${remoteip}/api/incidents`;

// credentials
const username = __ENV.SN_USER;
const password = __ENV.SN_PASS;

// auth required only in CI
const requireAuth = isCI;

// fail only when CI requires credentials
if (requireAuth && (!username || !password)) {
    throw new Error('Missing SN_USER or SN_PASS (required in CI)');
}

console.log(`Running k6 integration test against: ${base_url} | CI=${isCI} | auth=${requireAuth}`);

/**
 * Build request params dynamically
 */
function buildParams() {
    let headers = {
        'Content-Type': 'application/json',
    };

    if (requireAuth) {
        headers.Authorization = `Basic ${b64encode(`${username}:${password}`)}`;
    }

    return { headers };
}

let failedTestCases = new Counter('failedTestCases');

// k6 test configuration
export let options = {
    thresholds: {
        failedTestCases: ['count==0'],
        http_req_failed: ['rate==0'],
    },
    iterations: 1, // test each function one time
}

// assert-like check (= verify) that counts failures
let check = function (obj, conditionArray, tags) {
    // result is `false` if any check fails
    let result = loadTestingCheck(obj, conditionArray, tags || {});
    failedTestCases.add(result ? 0 : 1);
    return result;
}

// safe JSON parser that prevents k6 crash on failed requests
function safeJson(res, stepName) {
    if (!res || res.error || res.status !== 200) {
        console.error(`${stepName} failed`, {
            status: res && res.status,
            error: res && res.error,
        });

        failedTestCases.add(1);
        return null;
    }
    return res.json();
}

/**
 * Integration test for full create-and-delete lifecycle:
 * create, verify fields, delete, and confirm deletion
 *
 * @param json_payload json containing short_description and description for the incident
 */
function createAndDeleteIncidentTest(json_payload) {
    // CREATE
    const params = buildParams();
    // act: create the incident
    let createRes = http.post(`${base_url}`, JSON.stringify(json_payload), params);
    // assert: check that creation succeeded
    if (!check(createRes, {
        "incident creation returned 200": (r) => r && r.status === 200
    })) {
        return;
    }

    const incident = safeJson(createRes, "CREATE");
    if (!incident) return;

    // assert: check that incident has expected properties
    check(incident, {
        "incident has sys_id": (i) => i.hasOwnProperty("sys_id"),
        "incident has number": (i) => i.hasOwnProperty("number"),
        "short_description matches payload": (i) => i.short_description === json_payload.short_description,
        "description matches payload": (i) => i.description === json_payload.description
    });

    // DELETE
    // act: delete the incident
    let delRes = http.del(`${base_url}?number=${incident.number}`, null, params);
    // assert: check that deletion succeeded
    if (!check(delRes, {
        "incident deleted successfully": (r) => r && r.status === 200
    })) {
        return;
    }
    sleep(1);

    // VERIFY DELETION
    let getRes = http.get(`${base_url}?number=${incident.number}`, params);
    if (!check(getRes, {
        "GET after deletion returned 200": (r) => r && r.status === 200
    })) {
        return;
    }
    sleep(1);

    const incidents = safeJson(getRes, "VERIFY DELETE");
    if (!incidents) return;

    check(incidents.length, { "incident no longer exists": (len) => len === 0 });
}

/**
 * Integration test for get all incidents:
 * verifies HTTP 200, response is an array, and sample incident fields if present
 */
function getAllIncidentsTest() {
    const params = buildParams();
    let res = http.get(`${base_url}`, params);
    if (!check(res, {
        "GET all incident returned 200": (r) => r && r.status === 200
    })) {
        return;
    }

    const incidents = safeJson(res, "GET ALL");
    if (!incidents) return;

    check(incidents, { "response is an array": (arr) => Array.isArray(arr) });

    // check sample content if array not empty
    if (incidents.length === 0) {
        console.log("No incidents returned by the API.");
    } else  {
        check(incidents[0], {
            "first incident has sys_id": (i) => i.hasOwnProperty("sys_id"),
            "first incident has number": (i) => i.hasOwnProperty("number"),
            "first incident has short_description": (i) => i.hasOwnProperty("short_description")
        });
    }
}

/**
 * calls test methods
 */
export default function () {
    const json_payload = {
        short_description: "k6 test incident",
        description: "Created via automated test"
    };

    createAndDeleteIncidentTest(json_payload);
    getAllIncidentsTest()
}