# Load test

[Locust](https://locust.io) load test for `asset-service`. It creates, updates, reads and
deletes assets (and also hits the 404 paths), validating every status code, and deletes
what it created when it finishes.

## Setup

```bash
mise exec python -- python -m venv .venv   # or any python >= 3.10
.venv/bin/pip install -r requirements.txt
```

## Run

Start the service first (e.g. `docker compose up` in the parent directory, which exposes
it on `http://localhost:8080`).

Web UI (http://localhost:8089):

```bash
.venv/bin/locust -f locustfile.py --host http://localhost:8080
```

Headless, e.g. 20 users for 2 minutes:

```bash
.venv/bin/locust -f locustfile.py --host http://localhost:8080 \
  --headless -u 20 -r 5 -t 2m --csv results/run
```

Settings via environment variables: `ASSET_CONTAINER` (default `loadtest`) and
`PAYLOAD_KB` (default `4`).

To see the traffic in New Relic, run the service with the agent enabled
(`NEW_RELIC_LICENSE_KEY`, `NEW_RELIC_APP_NAME`) before starting the test.
