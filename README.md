# Kotlin Gym

A local-first web coding gym for Kotlin backend engineers. Practice design patterns in short exercises, run real Kotlin code, and compare your implementation to a reference solution.

## v0.1

- React + Monaco Editor; challenge list, starter code, draft persistence, reset, tests and solutions.
- Kotlin / Spring Boot REST API; challenge metadata and source files are classpath resources.
- A local Docker runner compiles submissions and executes independent Kotlin checks. Each run has its own temporary workspace, 60 s timeout, a one-run concurrency limit, bounded output, and container resource restrictions.
- Five exercises: Strategy, Decorator, Pipeline / Railway, Registry, Ports & Adapters.
- No login, database, external compiler API, or public hosting. Completion means a previous run passed, not that the current draft passes.

## Local setup (macOS/Linux)

Prerequisites: JDK 21, Gradle 8.14.x (e.g. 8.14.3, install via SDKMAN or official Gradle distribution), Node 22/npm, and Docker Desktop or a local Docker Engine. On macOS start Docker Desktop first. The development servers bind to loopback only. Do not expose either server publicly.

From the repository root:

```bash
java -version
node --version
gradle --version
docker info
docker build -t kotlin-gym-runner:0.1 ./runner
```

Terminal 1:

```bash
cd backend
gradle bootRun
```

Terminal 2:

```bash
cd frontend
npm install
npm run dev
```

Open http://127.0.0.1:5173 in a browser. Choose a challenge, edit the code, click Run tests. Starter code contains TODOs and is intentionally incomplete. Reveal solution shows a reference without replacing the draft. Reset asks before replacing the draft.

To smoke-test the API (backend and runner must be running):

```bash
curl -fsS http://127.0.0.1:8080/api/challenges
python3 -c 'import json; from pathlib import Path; print(json.dumps({"source":Path("backend/src/main/resources/challenges/strategy/Solution.kt").read_text()}))' | curl -fsS -H 'Content-Type: application/json' -d @- http://127.0.0.1:8080/api/challenges/strategy/run
```

Expected response status: `PASSED` with `4/4 passed` in output. Repeat with Starter.kt and expect `FAILED`.

## Content verification

With `kotlinc` available locally:

```bash
./scripts/verify-content.sh
```

The script checks reference implementations pass and incomplete starters exit nonzero. It does not exercise Docker, HTTP, or the browser. For full verification also execute `gradle -p backend test`, `npm --prefix frontend run build`, build the runner image, and run the smoke tests above. There are currently no backend unit/integration test files; the Gradle test command alone does not validate the API.

## Structure

```
backend/                         Spring Boot REST API
  src/main/kotlin/gym/            ChallengeBank, Controller, DockerRunner
  src/main/resources/challenges/ index.json + per-exercise sources
frontend/                        React + Monaco
runner/                          Dockerfile and compiler entrypoint
scripts/                         Content verification
```

Add exercises by adding an entry to `index.json` and creating an ID directory with `Starter.kt`, `Solution.kt`, `Tests.kt`. Use default-package Kotlin source, and a `fun main()` in `Tests.kt` (the runner executes `TestsKt`). Do not define a competing `TestsKt` or `main` in submissions.

## Safety and scope

This is a personal, trusted-user MVP, not a public online judge. Docker provides defense-in-depth, not a security guarantee against hostile code; the host Docker CLI has privileged access. Submission code can forge output or exit status. A production judge would need stronger isolation, authenticated requests, request-size limits before deserialization, independent trusted result reporting, durable cleanup, and operational controls. If cleanup fails, inspect `docker ps -a --filter name=kotlin-gym-` and remove only the identified abandoned container after confirming it is not active. Never run against a remote Docker context: the runner assumes local bind mounts. No Spring dependencies are available inside submissions in v0.1; multi-file Spring/JUnit exercises are future work. Kotlin checks rather than JUnit intentionally keep the exercise image independent of Maven downloads at run time. Gradle wrapper and npm lockfile are not included because dependency downloads were unavailable during generation; generate and commit them after successful local builds. The runner base image tag is not digest-pinned; pin it and verify compiler archive checksums before distributing the image. Review dependency versions/security updates before publishing. This release is not deployed.
