# Usage of Integration and Load Test

## Prerequisites
1. Install k6: https://grafana.com/docs/k6/latest/set-up/install-k6/
2. Verify Installation: `k6 version`
3. Start `ItsmBelegApplication` (make sure it is running before the test)

## Running Integration Test
Change directory into the `posttests` folder and run:
- without Docker:
```bash
k6 run ./integrationtests.js
```
- with Docker (Windows/Mac):
```bash
docker run -it --rm `
    -e REMOTE_IP=host.docker.internal:8080 `
    -v ${PWD}:/posttests `
    grafana/k6 run /posttests/integrationtests.js
```

## Running the Load Test
Change directory into the `posttests` folder and run:
- without Docker:
```bash
k6 run ./loadtest.js
```

- with Docker (Windows/Mac):
```bash
docker run -it --rm `
    -e LOCAL_DOCKER=true `
    -e REMOTE_IP=host.docker.internal:8080 `
    -v ${PWD}:/posttests `
    grafana/k6 run /posttests/loadtest.js
```