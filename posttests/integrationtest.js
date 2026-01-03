import http from 'k6/http'
import { Counter } from 'k6/metrics'
import { sleep, check as loadTestingCheck } from 'k6';

// TODO: ?
// docker run -it --rm -v $(pwd)/PostTests:/tmp/tests grafana/k6 run /tmp/tests/integrationtest.js

let failedTestCases = new Counter('failedTestCases');
let remoteip = '127.0.0.0:8000';
// TODO: remoteip von azure oder kubernetes? (ABER: nicht ins remote repo einchecken)
// let remoteip = __ENV.REMOTE_IP || '127.0.0.1:8000';

export let options = {
    thresholds: {
        failedTestCases: [{ threshold: 'count==0' }],
    },
    iterations: 1, // einmal Funktionen testen
}

// functional check (like assert)
let check = function (obj, conditionArray, tags) {
    // loadTestingCheck führt die eigentlichen Prüfungen durch
    // und liefert `true`, wenn alle Bedingungen erfüllt sind,
    // oder `false`, wenn mindestens eine Bedingung fehlschlägt
    let result = loadTestingCheck(obj, conditionArray, tags || {});
    // failedTestCases Counter erhöhen, wenn ein Check fehlschlägt
    // Erklärung:
    // - result === true  -> alles OK, Counter += 0 (keine Erhöhung)
    // - result === false -> Fehler, Counter += 1 (Zähler steigt)
    // Somit zählt failedTestCases immer die Anzahl fehlgeschlagener Checks
    failedTestCases.add(result ? 0 : 1);
    return result;
}

export default function () {
    let res = http.get(`http://${remoteip}/api/incidents`); // TODO: adjust

    // check for status 200: means we got a valid response
    check(res.status, {
       "API is working": (status) => status === 200
    });

    // verify ticket/incident length of at least > 0
    check(res.json().length, {
        "Got more than 1 Incident returned": (number_of_objects) => number_of_objects >= 1
    });

    // TODO: add own integration test

}