import http from 'k6/http';
import { Counter } from 'k6/metrics';
import { sleep, check as loadTestingCheck } from 'k6';
import { b64encode } from 'k6/encoding';

/**
 * Integration Tests
 *
 * AAA Pattern: Arrange (setup test scenario), Act (call method unter test), Assert (verify result)
 */

// determine host; CI=true means: remote test in Gitlab -> Auth needed
const isCI = __ENV.CI === 'true';

// fallback host: use REMOTE_IP if present, else localhost
const remoteip = __ENV.REMOTE_IP || '127.0.0.1:8080';
const base_url = `http://${remoteip}/api/incidents`;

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
    const headers = {
        'Content-Type': 'application/json',
    };

    if (requireAuth) {
        headers.Authorization = `Basic ${b64encode(`${username}:${password}`)}`;
    }

    return { headers };
}

const failedTestCases = new Counter('failedTestCases');

// k6 test configuration
export const options = {
    thresholds: {
        failedTestCases: ['count==0'],
        http_req_failed: ['rate==0'],
    },
    iterations: 1, // test each function one time
}

// assert-like check (= verify) that counts failures
const check = function (obj, conditionArray, tags) {
    // result is `false` if any check fails
    const result = loadTestingCheck(obj, conditionArray, tags || {});
    failedTestCases.add(result ? 0 : 1);
    return result;
}

/**
 * Integration test for full create-and-delete lifecycle:
 * create, verify fields, delete, and confirm deletion
 *
 * @param json_payload json containing short_description and description for the incident
 */
function createAndDeleteIncidentTest(json_payload) {
    const params = buildParams();

    const incident = createIncident(json_payload, params);
    if (!incident) return;

    deleteIncident(incident, params);

    verifyIncidentDeleted(incident, params);
}

/**
 * Integration test for get all incidents:
 * verifies HTTP 200, response is an array, and sample incident fields if present
 */
function getAllIncidentsTest() {
    const params = buildParams();
    const res = http.get(`${base_url}`, params);
    if (!assertStatus(res, "GET all incident returned 200")) return;

    const incidents = safeJson(res, "GET ALL");
    if (!incidents) return;

    check(incidents, { "response is an array": (arr) => Array.isArray(arr) });

    // check sample content if array not empty
    if (incidents.length === 0) {
        console.log("No incidents returned by the API.");
    } else  {
        checkIncidentFields(incidents[0]);
    }
}

/**
 * Calls test methods
 */
export default function () {
    const json_payload = {
        short_description: "k6 test incident",
        description: "Created via automated test"
    };

    createAndDeleteIncidentTest(json_payload);
    getAllIncidentsTest()
}

// --- HELPER FUNCTIONS ---

function createIncident(json_payload, params) {
    const res = http.post(`${base_url}`, JSON.stringify(json_payload), params);
    if (!assertStatus(res, "incident creation returned 200")) return;

    const incident = safeJson(res, "CREATE");
    if (!incident) return null;

    check(incident, {
        "incident has sys_id": (i) => i.hasOwnProperty("sys_id"),
        "incident has number": (i) => i.hasOwnProperty("number"),
        "short_description matches payload": (i) => i.short_description === json_payload.short_description,
        "description matches payload": (i) => i.description === json_payload.description
    });

    return incident;
}

function deleteIncident(incident, params) {
    const res = http.del(`${base_url}?number=${incident.number}`, null, params);
    if (!assertStatus(res, "incident deleted successfully")) return;
    sleep(1);
}

function verifyIncidentDeleted(incident, params) {
    const res = http.get(`${base_url}?number=${incident.number}`, params);
    if (!assertStatus(res, "GET after deletion returned 200")) return;
    sleep(1);

    const incidents = safeJson(res, "VERIFY DELETE");
    if (!incidents) return;

    check(incidents.length, { "incident no longer exists": (len) => len === 0 });
}

function checkIncidentFields(incident) {
    check(incident, {
        "first incident has sys_id": (i) => i.hasOwnProperty("sys_id"),
        "first incident has number": (i) => i.hasOwnProperty("number"),
        "first incident has short_description": (i) => i.hasOwnProperty("short_description")
    });
}

/**
 * Safe JSON parser that prevents k6 crash on failed requests
 *
 * @param res
 * @param stepName
 * @returns {*|null}
 */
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
 * Asserts HTTP status
 *
 * @param res
 * @param msg
 * @returns {*}
 */
function assertStatus(res, msg) {
    const success = check(res, { [msg]: (r) => r?.status === 200 });

    if (!success) {
        console.error(`Assertion failed: ${msg}`, {
            status: res?.status,
            body: res?.body?.slice(0, 200)
        });
        failedTestCases.add(1);
    }

    return success;
}