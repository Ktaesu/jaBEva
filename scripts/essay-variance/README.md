# 서술형 채점 편차 측정 (로컬 전용)

같은 합성 답안을 여러 번 AI 채점에 보내 점수가 얼마나 흔들리는지 잰다. 운영 서버가 아니라 **로컬 서버**를 대상으로 한다. 호출마다 무료 Gemini 한도(분당 15회, 하루 500회)를 쓰고, 로컬 `backend/.env`의 키는 운영과 같은 한도를 나눠 쓴다. 실행 전에 `--dry-run`으로 호출 횟수를 확인한다.

## 판정 기준

`(문항, good/weak)` 묶음마다 AI가 채점한 표본만 센다. 자체 채점으로 빠진 표본(`mode != AI`)은 제외한다.

| 상태 | 조건 |
|---|---|
| `insufficient` | AI 표본이 3개 미만 (그 답안만 다시 돌린다) |
| `over` | 점수 범위(최대−최소)가 10 초과, 또는 합격선(70) 기준 합격/불합격이 섞임 |
| `ok` | 그 외 |

## 테스트

```powershell
node --test "scripts/essay-variance/*.test.mjs"
```

`node --test scripts/essay-variance/`처럼 디렉터리를 넘기면 Node 24에서는 실패하므로 글롭 패턴을 쓴다.

## 로컬 서버 띄우기

절차는 `docs/m2-smoke-test.md`의 "재현 절차"와 같다. 8080/5432를 다른 서비스가 쓰므로 DB는 5433, 서버는 8081로 띄운다.

1. `backend/.env`에 `GEMINI_API_KEY`를 적는다(gitignore 대상, 키 값은 문서·커밋·채팅에 남기지 않는다).
2. DB: `docker run --rm -e POSTGRES_PASSWORD=pw -e POSTGRES_DB=quiz -p 5433:5432 postgres:17-alpine`
3. 서버(PowerShell, `backend/`에서). 측정 중 앱 자체 한도(IP, 전역)에 걸리지 않도록 높인다. 이 서버는 Gemini 키가 있고 한도가 높으므로 **로컬 주소(`127.0.0.1`)에만 바인딩**하고(다른 호스트가 접속하면 측정과 무관한 요청이 운영과 나눠 쓰는 Gemini 한도를 소진할 수 있다), 측정이 끝나면 바로 종료한다:

```powershell
$env:SERVER_ADDRESS="127.0.0.1"
$env:PORT=8081
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5433/quiz"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="pw"
$env:GRADING_QUOTA_PER_IP_PER_DAY=1000
$env:GRADING_QUOTA_GLOBAL_PER_DAY=1000
./gradlew bootRun
```

## 실행

답안 파일 형식(`answers.json`): `[{ "questionId": "...", "label": "good" | "weak", "text": "..." }]`. 답안은 합성 데이터만 쓰고 2000자 이하로 한다.

```powershell
# 호출 횟수와 예상 시간만 확인 (요청을 보내지 않음)
node scripts/essay-variance/run.mjs --dry-run --answers scripts/essay-variance/answers.json --repeat 3 --rpm 12

# 실제 측정
node scripts/essay-variance/run.mjs --base-url http://localhost:8081 --answers scripts/essay-variance/answers.json --repeat 3 --rpm 12 --out <저장 경로>.json
```

- `--rpm`은 분당 요청 수 상한이다. 요청 간격은 `60000/rpm` ms 이상이며, 모델 한도(분당 15회)보다 낮게 둔다.
- 화면과 `--out`에는 점수·모드·폴백 사유만 남고 답안 원문과 키는 남지 않는다.
- 네트워크 오류나 HTTP 오류는 폴백 표본(`http-<상태>`, `network`)으로 기록되어 AI 표본에서 빠진다.
