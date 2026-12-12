# Kotlin Gym

A local-first web coding gym for Kotlin backend engineers. Practice design patterns in short exercises, run real Kotlin code, and compare your implementation to a reference solution.

## 로컬 실행 (macOS / Linux)

JDK 21과 Node.js 22 이상(npm 포함), curl, Docker Desktop 또는 로컬 Docker Engine이 필요합니다.
Docker를 켜고 저장소 루트에서 실행하세요. Gradle은 포함된 Wrapper가 설치합니다.

```bash
./start.sh
```

첫 실행은 의존성과 채점 이미지를 내려받습니다. 빌드가 끝나면 브라우저에서 http://127.0.0.1:8090 이 열립니다.
서버와 화면은 같은 포트를 사용합니다. 종료는 Ctrl+C, 포트 변경은 `PORT=9090 ./start.sh`,
브라우저 자동 실행 생략은 `OPEN_BROWSER=0 ./start.sh`입니다. 소스 수정 후 재실행하거나 아래 개발 서버를 사용하세요.
개인 학습용이므로 신뢰하는 코드만 실행하고 서버를 외부에 공개하지 마세요.

## Practice catalogue

- React + Monaco Editor; challenge list, starter code, draft persistence, reset, tests and solutions.
- Kotlin / Spring Boot REST API; challenge metadata and source files are classpath resources.
- A local Docker runner compiles submissions and executes independent Kotlin checks. Each run has its own temporary workspace, 60 s timeout, a one-run concurrency limit, bounded output, and container resource restrictions.
- Design patterns (PATTERN): Strategy, Decorator, Pipeline / Railway, Registry, Ports & Adapters.
- System design (SYSTEM_DESIGN): Cache Aside (BEGINNER), Idempotency (INTERMEDIATE), Circuit Breaker (ADVANCED). Exercises model sequential requests in one process. Read the solution notes for distributed-system trade-offs.
- Filter by category and difficulty. Next exercise cycles through unfinished items in the filtered list. Test filtering with `node --test frontend/test/*.js`.
- No login, database, external compiler API, or public hosting. Completion means a previous run passed, not that the current draft passes.

## Development servers (macOS/Linux)

Prerequisites: JDK 21, Node 22/npm, and Docker Desktop or a local Docker Engine. On macOS start Docker Desktop first. The development servers bind to loopback only. Do not expose either server publicly.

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
./gradlew bootRun
```

Terminal 2:

```bash
cd frontend
npm ci
npm run dev
```

Open http://127.0.0.1:5173 in a browser. Choose a challenge, edit the code, click 테스트 실행. Starter code contains TODOs and is intentionally incomplete. 참고 풀이와 비교 shows a reference without replacing the draft. 초기화 asks before replacing the draft.

To smoke-test the API (backend and runner must be running):

```bash
curl -fsS http://127.0.0.1:8090/api/challenges
python3 -c 'import json; from pathlib import Path; print(json.dumps({"source":Path("backend/src/main/resources/challenges/strategy/Solution.kt").read_text()}))' | curl -fsS -H 'Content-Type: application/json' -d @- http://127.0.0.1:8090/api/challenges/strategy/run
```

Expected response status: `PASSED` with `4/4 passed` in output. Repeat with Starter.kt and expect `FAILED`.

## Content verification

With `kotlinc` available locally:

```bash
./scripts/verify-content.sh
```

The script checks reference implementations pass and incomplete starters exit nonzero. It does not exercise Docker, HTTP, or the browser. For full verification also execute `./backend/gradlew -p backend test`, `npm --prefix frontend run build`, build the runner image, and run the smoke tests above. The backend tests check the catalogue and resource lookup. Verify grading through the API separately.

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

This is a personal, trusted-user MVP, not a public online judge. Docker provides defense-in-depth, not a security guarantee against hostile code; the host Docker CLI has privileged access. Submission code can forge output or exit status. A production judge would need stronger isolation, authenticated requests, request-size limits before deserialization, independent trusted result reporting, durable cleanup, and operational controls. If cleanup fails, inspect `docker ps -a --filter name=kotlin-gym-` and remove only the identified abandoned container after confirming it is not active. Never run against a remote Docker context: the runner assumes local bind mounts. No Spring dependencies are available inside submissions in v0.1; multi-file Spring/JUnit exercises are future work. Kotlin checks rather than JUnit intentionally keep the exercise image independent of Maven downloads at run time. Use Gradle 8.14.3 and npm ci. Rootless Docker without cgroups cannot enforce all resource limits. Only run trusted code.

## 연습 문제 추가

1. `backend/src/main/resources/challenges/index.json`에 고유한 소문자 ID, category (PATTERN 또는 SYSTEM_DESIGN), difficulty (BEGINNER, INTERMEDIATE, ADVANCED), 패턴, 제목, 예상 시간, 설명, 조건, 힌트와 해설을 추가합니다.
2. 같은 이름의 폴더에 시작 코드와 참고 풀이를 작성합니다. 둘의 공개 인터페이스는 같아야 합니다.
3. `Tests.kt`에서 `fun main() = suite("동작 이름" to { check(...) })` 형태로 성공, 예외, 확장 시나리오를 검증합니다. 공통 채점 함수는 상위 폴더의 `Suite.kt`에서 자동으로 합쳐집니다.
4. `bash scripts/verify-content.sh`로 참고 풀이 통과와 시작 코드 실패를 확인하고 백엔드를 다시 시작합니다. 화면은 목록에서 자동 생성됩니다.
