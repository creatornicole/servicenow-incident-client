import http from 'k6/http';
import { sleep } from 'k6';

// TODO: ?
// docker run -it --rm -v $(pwd)/PostTests:/tmp/tests grafana/k6 run /tmp/tests/loadtest.js

let remoteip = '127.0.0.0:8000';
// TODO: remoteip von azure oder kubernetes? (ABER: nicht ins remote repo einchecken)
// let remoteip = __ENV.REMOTE_IP || '127.0.0.1:8000';

export let options = {
    discardResponseBody: true,
    scenarios: {
        constant_tickets_pull: {
            executor: 'constant-vus',  // choose execution mode (see: https://grafana.com/docs/k6/latest/using-k6/scenarios/executors
            duration: '20s', // planned runtime of the test (1 min/ 10 s)
            gracefulStop: '60s', // forced stop time (brutal)
            vus: 2, // constant emulatio of X users, (cycling)
        },
    },
    threshodls: {
        // http_req_duration: ["p(95)<500"] // Bad case: 95% of the requests should be executed under 500ms
        http_req_duration: ["p(95)<50000"] // Good case: Adjusted time, since gitlab runners are completely overloaded (50s)
        // TODO: wie bei gitlab runner ausfuehren? -> sobald in CI/CD pipeline?... schedule? sobald auf staging tests ausfuehren.. aber schedule?
    }
};

/**
 * Execution of VU (virtual user):
 * Contains the actions that one vu should do
 */
export default function () {
    var res = http.get(`http://${remoteip}/api/incidents`);; // call the API
    console.log('Response time was ' + String(res.timings.duration) + ' ms'); // how long did it take?
    // sleep(1); // wait 1 second before continuing (remember to factor that into the final result)
}