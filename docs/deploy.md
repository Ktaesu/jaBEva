# 배포 가이드 (Neon + Render + Vercel)

설계 문서 §12(배포와 운영)의 실행 절차입니다. 아래 "수동 절차"는 계정 생성이 필요하므로 사람이 직접 수행합니다.

## 1. 구성 요약

```
모바일 브라우저(PWA) -> Vercel (Next.js, /api/* rewrite) -> Render (Spring Boot, Docker) -> Neon (PostgreSQL)
```

- 프론트엔드: Vercel. `frontend/src/proxy.ts`가 `/api/*` 요청을 `BACKEND_URL`로 rewrite 하면서 `X-Edge-Secret` 헤더를 붙입니다.
- 백엔드: Render Web Service(Docker). 기동 시 이미지에 포함된 `content/`를 읽어 DB에 시드합니다.
- DB: Neon PostgreSQL. 스키마는 Flyway가 기동 시 적용합니다.
- CI: GitHub Actions(`.github/workflows/ci.yml`)가 테스트/린트/빌드만 수행합니다. 배포는 Render/Vercel의 GitHub 연동이 담당합니다.

## 2. 환경 변수

| 대상 | 변수 | 설명 |
|---|---|---|
| 백엔드 | `SPRING_DATASOURCE_URL` | JDBC URL. 예: `jdbc:postgresql://<neon-host>/<db>?sslmode=require` |
| 백엔드 | `SPRING_DATASOURCE_USERNAME` | DB 사용자 |
| 백엔드 | `SPRING_DATASOURCE_PASSWORD` | DB 비밀번호 (저장소에 커밋 금지) |
| 백엔드 | `CONTENT_ROOT` | 이미지 안에서 `/app/content`로 이미 설정됨. 보통 건드리지 않음 |
| 백엔드 | `PORT` | Render가 주입. `application.properties`의 `server.port=${PORT:8080}`로 매핑 (기본 8080) |
| 백엔드 | `GEMINI_API_KEY` | (M2, 선택) Gemini API 키. **비우거나 설정하지 않으면** 앱은 정상 기동하고 AI 채점 요청은 자가 채점으로 전환됨(`unavailable`). 저장소 커밋·로그 출력 금지 |
| 프론트엔드 | `BACKEND_URL` | Render 서비스 URL (예: `https://<service>.onrender.com`). `proxy.ts`가 요청 시점에 읽음. 값을 바꾼 뒤에는 재배포해야 반영됨 |
| 프론트엔드 | `EDGE_SHARED_SECRET` | (M2, 권장) 백엔드 `GRADING_QUOTA_EDGE_SECRET`과 **같은 값**. 길고 무작위인 문자열. 서버 전용이므로 `NEXT_PUBLIC_` 접두사를 붙이지 않음. Production과 Preview 모두 설정 (7절 참고) |
| 백엔드 | `GRADING_QUOTA_EDGE_SECRET` | (M2, 권장) 프론트 `EDGE_SHARED_SECRET`과 같은 값. 설정하면 `X-Edge-Secret`이 맞는 요청에서만 클라이언트 IP 헤더를 믿음 |

M2 채점 설정값(모두 선택. 환경 변수로 바꾸려면 Spring 규칙대로 `GRADING_PASS_SCORE`, `GRADING_QUOTA_PER_IP_PER_DAY`처럼 쓴다):

| 속성 | 기본값 | 설명 |
|---|---|---|
| `grading.pass-score` | 70 | 서술형 합격 점수(이상이면 정답 처리) |
| `grading.max-answer-length` | 2000 | 답안 최대 글자 수(초과 시 400) |
| `grading.timeout-seconds` | 20 | AI 호출 연결·읽기 타임아웃(초과 시 자가 채점 전환) |
| `grading.zone` | `Asia/Seoul` | 한도 카운터가 날짜 변경을 판단하는 시간대 |
| `grading.quota.per-ip-per-day` | 10 | IP별 하루 AI 채점 횟수 |
| `grading.quota.global-per-day` | 350 | 서비스 전체 하루 AI 채점 횟수 |
| `grading.quota.trusted-proxy-hops` | 1 | `X-Forwarded-For` 오른쪽에서 건너뛸 신뢰 프록시 수 (7절 참고) |
| `grading.quota.client-ip-header` | (빈 값) | 신뢰하는 엣지 프록시가 매 요청 덮어쓰는 클라이언트 IP 헤더 이름. 설정하면 `X-Forwarded-For`보다 우선한다. Vercel 경유 배포는 `x-vercel-forwarded-for` (7절 참고) |
| `grading.quota.edge-secret` | (빈 값) | 설정하면 `X-Edge-Secret`이 이 값과 같은 요청에서만 `client-ip-header`를 믿는다. 아니면(직접 호출, 값 불일치) 접속 주소로 집계한다 (7절 참고) |
| `grading.gemini.model` | `gemini-3.5-flash-lite` | 사용할 Gemini 모델 |
| `grading.gemini.base-url` | `https://generativelanguage.googleapis.com/v1beta` | API 기준 주소 |
| `grading.admin-token` | (빈 값) | 설정하면 `GET /api/admin/grading-stats`가 `X-Admin-Token` 헤더로 열린다. 비어 있으면 404 (환경 변수 `GRADING_ADMIN_TOKEN`). 길고 무작위인 값을 쓴다 |

JVM 옵션은 이미지의 `JAVA_TOOL_OPTIONS`(`-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k`)로 설정되어 있습니다.
로컬 검증(512MB 제한 컨테이너, Postgres 17)에서 기동에 약 17초, 유휴 메모리 약 220MiB, OOM 없음을 확인했습니다.

## 3. 배포 직전 확인 체크리스트 (무료 플랜 조건)

아래는 변경될 수 있으므로 배포 직전에 각 서비스의 공식 페이지에서 다시 확인합니다.

- [ ] [확인 필요] Render 무료 플랜: 유휴 시 슬립/콜드 스타트 동작, 메모리 512MB 한도, 월 사용 시간
- [ ] [확인 필요] Neon 무료 플랜: 저장 용량, compute 시간, 유휴 시 suspend(깨어나는 지연) 정책
- [ ] [확인 필요] Vercel Hobby: 비상업적 이용 조건 등 약관

## 4. 수동 절차 (순서대로, 사람이 수행)

1. **GitHub 저장소 생성 및 push**: 이 저장소를 GitHub에 올리고 Actions의 CI(`backend`, `frontend` 잡)가 통과하는지 확인합니다.
2. **Neon**: 프로젝트와 데이터베이스를 생성하고, 연결 정보(호스트, DB명, 사용자, 비밀번호)를 확인합니다. JDBC URL 형태로 `SPRING_DATASOURCE_URL`을 준비합니다(`sslmode=require`). Neon 기본 연결 문자열은 풀러(`-pooler`) 엔드포인트이므로, Flyway/JDBC에는 풀러가 아닌 직접(direct, non-pooled) 연결 문자열을 사용합니다 [확인 필요].
3. **Render** (New > Web Service, 저장소 연결):
   - Runtime: Docker
   - Dockerfile Path: `backend/Dockerfile`
   - Root Directory: 비워 둠(저장소 루트 = 빌드 컨텍스트). `content/`를 이미지에 복사하려면 루트가 컨텍스트여야 합니다.
   - Instance type: Free (조건은 3절 참고)
   - Environment: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
   - Health Check Path: `/api/health`
   - Auto-Deploy: On, Build Filters(경로 필터)에 Included Paths로 `backend/**`, `content/**` 지정 (프론트 변경에는 재배포하지 않음). CI가 통과한 뒤에만 배포하려면 Auto-Deploy 옵션을 "After CI checks pass"로 설정할 수 있습니다 [확인 필요].
   - 배포 후 `https://<service>.onrender.com/api/health`가 200인지, `/api/categories`에 콘텐츠가 나오는지 확인합니다.
4. **Vercel** (Add New Project, 같은 저장소):
   - Root Directory: `frontend`
   - Environment Variable: `BACKEND_URL` = Render 서비스 URL (첫 배포 전에 설정). Production뿐 아니라 **Preview** 환경에도 같은 변수를 설정해야 합니다(없으면 Preview 배포가 localhost로 rewrite 됨). 서술형 AI 채점을 쓰면 `EDGE_SHARED_SECRET`도 같은 두 환경에 설정합니다(7절).
   - 배포 후 사이트에서 `/api/health`가 프록시되어 200인지 확인합니다.
5. **PWA 설치 확인(모바일)**: 모바일 브라우저로 Vercel URL에 접속해 홈 화면에 추가하고, 초급 문제 풀이가 되는지 확인합니다.
   - Android Chrome: 메뉴 > 앱 설치 / 홈 화면에 추가
   - iOS Safari: 공유 > 홈 화면에 추가

## 5. 운영 메모

- **콜드 스타트**: 무료 인스턴스가 슬립 상태면 첫 요청에 30~60초가 걸릴 수 있습니다 [확인 필요: JVM 콜드 스타트는 더 길 수 있으므로 첫 배포 후 실측]. 앱은 이때 깨우는 중(wake-up) 화면을 보여줍니다.
- **중복 인스턴스 기동**: 배포 중 Render 인스턴스 둘이 동시에 기동하면 한쪽이 시드 insert에서 충돌해 실패 후 재시작될 수 있습니다. 알려진 현상이며 무해합니다(재시작 후 정상).
- **콘텐츠 갱신**: `content/` 변경이 main에 반영되면 경로 필터에 의해 Render가 재배포되고, 기동 시 시드가 갱신됩니다.

## 6. 배포 결과 (2026-12-09, main `7d29bfd` 기준 M1)

| 대상 | 값 |
|---|---|
| 프론트엔드 (Vercel Hobby) | https://jabeva-frontend.vercel.app (프로젝트명 `jabeva-frontend`, Root Directory `frontend`) |
| 백엔드 (Render Free, Singapore) | https://jabeva-backend.onrender.com (서비스명 `jaBEva-backend`, Docker, Dockerfile `backend/Dockerfile`) |
| DB (Neon Free, Singapore) | 프로젝트 `jaBEva`, DB `neondb`, 브랜치 `production`, PostgreSQL 18.7 |

검증 결과:

- 백엔드 첫 배포: 빌드 포함 3분 21초, `Started QuizApplication in 104.098 seconds` (무료 플랜 0.1 CPU. 로컬 검증의 약 17초보다 훨씬 느림).
- Flyway 마이그레이션 1건 적용, 기동 시 콘텐츠 시드 `inserted=20`.
- `/api/health` 200, `/api/categories`에 인증/인가 카테고리와 키워드(JWT, 세션 vs 토큰 인증) 정상 응답.
- Vercel 공개 주소의 `/api/health`, `/api/categories`가 Render로 프록시되어 동일하게 응답 (`BACKEND_URL` 반영 확인).

실제 설정에서 알게 된 점:

- Neon: JDBC에는 풀러가 아닌 direct 호스트(`-pooler` 없음)를 사용했고, Flyway 마이그레이션이 문제없이 적용됨. `channel_binding=require`는 JDBC URL에 넣지 않고 `sslmode=require`만 사용.
- Render: 서비스 포트는 `PORT`(10000)가 주입되어 `server.port=${PORT:8080}`로 매핑됨. 기동 중 "No open ports detected" 로그가 잠시 보이지만 기동이 끝나면 정상 (JVM 기동이 오래 걸려서 나타남).
- Vercel: 프로젝트 이름은 소문자만 허용 (`jaBEva`는 에러, `jabeva-frontend`로 생성). 첫 배포 때 이메일 6자리 코드로 본인 확인이 필요했음. 개별 배포 URL은 Vercel 인증 보호로 302가 나오며, 공개 접속은 프로덕션 도메인을 사용.
- 비밀번호 등 비밀 값은 각 서비스의 환경 변수에만 있고 저장소에는 없음.

아직 확인하지 않은 것:

- [x] 모바일 PWA 설치와 초급 문제 풀이 (4절 5단계): 홈 화면 설치와 문제 풀이 정상 동작 확인 (2026-12-09)
- [ ] 슬립 후 첫 요청의 실제 콜드 스타트 시간 (5절 [확인 필요])
- [ ] 3절 체크리스트의 무료 플랜 조건 (Render 슬립/시간 한도, Neon 용량/suspend, Vercel Hobby 약관)
- [x] Render Build Filters(Included Paths `backend/**`, `content/**`)와 Vercel `BACKEND_URL`(Production and Preview) 설정 완료 (2026-12-09)

## 7. M2 서술형 AI 채점 운영

설계: `docs/superpowers/specs/2026-12-09-m2-ai-grading-design.md`. 서술형(ESSAY)만 Gemini로 루브릭 항목별 채점하고, 실패하면 자가 채점으로 자동 전환합니다.

### 키 설정

- Render 대시보드의 Environment에 `GEMINI_API_KEY`를 추가합니다(Google AI Studio에서 발급, 2026-12 기준 신용카드 입력 없이 발급됨). 추가 후 서비스가 재시작되어야 반영됩니다.
- 키가 없거나 비어 있으면 AI 경로는 항상 `unavailable`로 자가 채점 전환됩니다. 객관식·단답과 서술형 자가 채점은 키와 무관하게 동작합니다.
- 무료 티어 입력은 Google의 서비스 개선에 쓰일 수 있습니다(공식 가격 페이지 기준). 그래서 프런트는 "답안이 외부 AI 서비스로 전송됩니다" 안내를 두고, 사용자가 AI 채점 버튼을 누를 때만 보냅니다. 서버는 답안을 DB·로그에 남기지 않습니다.
- 모델별 무료 한도(분당/일일)는 AI Studio의 Rate Limit 페이지에서 확인합니다. 2026-12-10 확인: `gemini-3.5-flash-lite` 무료 RPM 15 / TPM 250K / RPD 500(`gemini-2.5-flash-lite`는 RPM 10 / RPD 20). 기본 `grading.quota.global-per-day`(350)는 RPD의 약 70%입니다. 모델을 바꾸거나 한도가 줄면 이 값을 RPD의 70~80% 이하로 낮춥니다.

### 한도 카운터

- IP별·전체 한도는 서버 메모리에 있습니다. **재시작(재배포, 무료 플랜 슬립 후 기동)하면 초기화됩니다.** 인스턴스가 하나라는 전제입니다.
- 날짜는 `grading.zone`(기본 `Asia/Seoul`) 기준으로 바뀝니다.
- 한도 초과 시 오류 없이 `fallbackReason=quota`로 자가 채점 응답이 갑니다.

### 채점 결과 모니터링

- `GET /api/admin/grading-stats` (헤더 `X-Admin-Token`)가 서버 시작 이후 결과별 횟수를 돌려줍니다: `AI`(성공), `TIMEOUT`, `ERROR`, `INVALID`(응답 형식 오류), `QUOTA`(한도 초과), `UNAVAILABLE`(키 없음), `SELF`(자가 채점 요청). 답안·키·IP는 담지 않습니다. `GRADING_ADMIN_TOKEN`이 없으면 404입니다.
  - 예: `curl -H "X-Admin-Token: <토큰>" https://<service>.onrender.com/api/admin/grading-stats`
- **경고 로그:** 최근 AI 호출 20건 중 절반을 넘는 11건 이상이 `TIMEOUT`/`ERROR`이면 `AI grading is failing ...` WARN을 10분에 한 번 남깁니다(Render Logs에서 확인). 키, 모델명(`grading.gemini.model`), 무료 한도를 점검하세요. 한도(`QUOTA`)와 키 없음(`UNAVAILABLE`)은 호출이 아니라서 세지 않습니다.
- **`QUOTA`가 갑자기 많아지면** 한도를 다 쓴 것이거나, 엣지 비밀 헤더를 쓰는 배포라면 Vercel·Render의 비밀 값 불일치일 수 있습니다.
- 카운터는 메모리에만 있어 재시작하면 0으로 돌아갑니다. 알림(메일·푸시)은 만들지 않았고, 직접 조회하거나 로그를 봅니다.
- **AI 채점이 갑자기 안 될 때 점검 순서:** (1) 위 조회에서 `ERROR`/`TIMEOUT`/`QUOTA`/`UNAVAILABLE` 중 무엇이 늘었는지, (2) AI Studio에서 키와 모델이 살아 있는지, (3) 모델별 무료 한도가 줄지 않았는지.

### `trusted-proxy-hops` 실측 결과 (2026-12-14)

Vercel 주소(`/api/*` rewrite)로 실측했습니다.

- 정상 요청: 이 컴퓨터가 한도(IP당 10회)를 다 쓴 뒤에도 휴대폰 모바일 데이터의 첫 요청은 AI로 채점되었습니다. 즉 `trusted-proxy-hops=1`에서 사용자별 IP가 구분됩니다.
- 한도 초과: 같은 IP의 11번째 요청은 `fallbackReason=quota`로 응답했습니다. 한도를 채운 요청은 AI 응답이 형식 검증에 실패해 자가 채점으로 전환된 건도 1회로 계산됩니다.
- **알려진 한계:** 클라이언트가 `X-Forwarded-For: a, b`처럼 쉼표로 이어 붙인 값을 보내면 Vercel이 그대로 전달하고 Render가 자기 쪽 주소를 덧붙이므로, `hops=1`이 클라이언트가 넣은 마지막 값(`b`)을 IP로 고릅니다. 값을 바꿔 가며 IP당 한도를 우회할 수 있습니다. `hops`를 바꿔도 해결되지 않습니다.
- **완화:** `grading.quota.client-ip-header=x-vercel-forwarded-for`(환경 변수 `GRADING_QUOTA_CLIENT_IP_HEADER`)를 설정하면 Vercel이 덮어쓰는 헤더의 첫 값을 IP로 씁니다. 다만 `edge-secret`을 함께 설정하지 않으면 Render 주소로 직접 요청하는 사람은 이 헤더도 위조할 수 있습니다(아래 "엣지 비밀 헤더" 절). 그 경우에도 **전체 하루 상한(`global-per-day`)이 Gemini 호출 총량과 비용을 막습니다.** 우회가 가능하다는 것은 한 사용자가 전체 한도를 혼자 쓸 수 있다는 뜻이며, 그동안 다른 사용자는 자가 채점으로 전환됩니다.
- 이 설정이 실제로 적용되는지는 배포 후 위조 헤더 `X-Forwarded-For: a, b`로 확인합니다. 설정이 없으면 `hops=1`은 클라이언트가 넣은 마지막 값 `b`를 IP로 고르므로 바꿀 값은 `a`가 아니라 `b`입니다. 먼저 `b`를 고정한 채로 IP당 한도를 채우고, 그다음 `b`를 새 미사용 값으로 바꿔 보냅니다. 설정이 적용되었다면 `quota`가 유지되어야 하고(Vercel이 덮어쓴 실제 IP로 집계되므로), 적용되지 않았다면 새 `b`가 새 IP로 취급되어 한도를 통과합니다. 한도를 통과했다는 판정은 `mode=AI`뿐 아니라 `fallbackReason`이 `invalid`·`timeout`·`error`인 응답도 포함합니다(한도 검사 뒤에 Gemini 호출이나 응답 검증이 실패한 경우). `quota`만 한도 초과이고, `unavailable`은 AI 제공자 자체가 없는 상태(API 키 미설정)라 한도 검사 전에 반환되므로 판정할 수 없습니다. 아래 대조 요청에도 같은 구분을 적용합니다. 단, 전체 하루 상한이 이미 소진되었다면 설정이 적용되지 않았어도 모든 요청이 `quota`로 나오므로 이 결과만으로는 판정할 수 없습니다. 검증 전후에 다른 네트워크(예: 휴대폰 모바일 데이터)의 미사용 IP로 AI 채점이 되는지 대조 요청을 보내고, 대조 요청도 `quota`를 받으면 전체 예산 소진 가능성이 있으니 이 검증으로 설정 적용 여부를 판정하지 않습니다(서버 재시작으로 카운터를 초기화한 뒤 다시 확인).

### 엣지 비밀 헤더 (`X-Edge-Secret`)

Render 주소로 직접 요청하는 사람이 `x-vercel-forwarded-for`를 위조해 IP별 한도를 우회하지 못하게 하는 장치입니다.

- 동작: Vercel의 `proxy.ts`가 백엔드로 보내는 요청에 `X-Edge-Secret`(= `EDGE_SHARED_SECRET`)을 붙입니다. 백엔드는 `GRADING_QUOTA_EDGE_SECRET`이 설정돼 있으면 **이 헤더가 같은 요청에서만** `client-ip-header`를 믿습니다. 그렇지 않은 요청(직접 호출, 값 불일치)은 `X-Forwarded-For`도 믿지 않고 접속 주소로만 집계하므로, 직접 호출하는 사람은 모두 한 묶음(IP당 10회)을 함께 씁니다. 정상 사용자의 한도에는 영향이 없습니다.
- 설정: 길고 무작위인 값을 하나 만들어 Vercel `EDGE_SHARED_SECRET`(**Production과 Preview 모두**)과 Render `GRADING_QUOTA_EDGE_SECRET`에 같은 값으로 넣고, 양쪽을 재배포합니다. 값은 저장소·로그·채팅에 남기지 않고, `NEXT_PUBLIC_` 접두사를 붙이지 않습니다. 값을 바꿀 때도 양쪽을 함께 재배포합니다.
- **주의(조용히 깨지는 경우):** 양쪽 값이 다르거나 Vercel Preview에 값이 없으면 오류 없이 모든 정상 요청이 Render 접속 주소 하나로 집계되어, 그날 10번째 요청부터 전원이 `fallbackReason=quota`로 자가 채점됩니다. 이때 백엔드는 `Request has x-vercel-forwarded-for but no matching X-Edge-Secret` 경고를 10분에 한 번 남깁니다(값은 로그에 쓰지 않음). 설정 직후에는 Vercel 주소에서 AI 채점이 되는지 꼭 확인합니다.
- 확인 방법(Production과 Preview에서 각각): 불일치는 "첫 요청이 AI로 채점되는지"만으로는 못 잡습니다(공용 한도에 여유가 있으면 통과). 다음 순서로 봅니다.
  1. 한 네트워크에서 Vercel 주소로 서술형을 IP당 한도(10회)만큼 AI로 채점합니다. 11번째가 `fallbackReason=quota`면 IP별 집계가 동작합니다.
  2. **다른 네트워크**(휴대폰 모바일 데이터 등)에서 같은 Vercel 주소로 요청해 `mode=AI`가 오는지 봅니다. `quota`가 오면 비밀 값 불일치(또는 Preview에 값 없음)로 모두가 한 묶음이 된 것입니다. 단, 전체 하루 상한이 이미 소진됐다면 판정할 수 없습니다.
  3. Render 주소로 직접 `x-vercel-forwarded-for`를 바꿔 가며 IP당 한도보다 많이 요청해 `quota`가 나오는지 봅니다(값을 바꿔도 같은 묶음). 전체 하루 상한을 소모하니 필요한 만큼만 합니다.
- 한계: 여러 IP를 돌려 쓰는 요청(VPN 등)은 IP별 한도를 넘길 수 있습니다. 총량은 `global-per-day`가 막습니다.

### 의도적으로 하지 않은 것 (2026-12-15 결정)

- **분당 제한 없음:** 하루 한도만 있습니다. 짧은 시간에 몰려 Gemini가 429를 주면 그 요청은 자가 채점으로 전환됩니다. 전환이 잦으면 분당 제한(RPM 15의 약 70%, 10회 이하)을 앱에 추가합니다.
- **429 실호출 검증 없음:** 단위 테스트와 `MockRestServiceServer`로만 확인했습니다. 운영에서 429가 나오면 자가 채점으로 전환되는지만 확인합니다.
- **보류한 개선:** 채점 품질 개선(표본 확대, 점수 편차 측정, 프롬프트·모델 조정)은 `docs/backlog.md`에 있습니다.

### M3 운영 점검 결과 (2026-12-18)

M3 설계(`docs/superpowers/specs/2026-12-18-m3-content-expansion-design.md` 5.2절)의 운영 관찰 3건을 확인했습니다. 키, 토큰, 답안은 기록하지 않았습니다.

| 점검 | 결과 |
|---|---|
| `error` 폴백 원인 가르기 | 상태코드 로그(`Gemini returned HTTP <코드>`)는 12-18 01:47(KST) 기동분부터 반영돼 있습니다. Render 로그를 최근 7일(Hobby 플랜 최대) 검색했을 때 이 문구가 한 건도 없었고, `grading-stats`도 재시작(2026-12-17T16:46:57Z) 이후 모든 카운터가 0이었습니다. **분류할 표본이 없습니다.** 429가 잦은지는 아직 알 수 없으므로 분당 제한 추가는 계속 보류합니다. |
| Render 직접 호출이 묶이는 주소 | `no matching X-Edge-Secret` 경고가 7일간 없었고 `QUOTA`도 0입니다. 다만 호출 자체가 없었기 때문이라 **판정할 수 없습니다.** 트래픽이 생긴 뒤 `grading-stats`와 로그를 다시 봅니다. |
| Preview 배포의 엣지 시크릿 | `dev` 브랜치 Preview 주소에서 서술형 문항에 합성 답안 1건을 AI 채점해 `mode=AI`로 응답(항목별 AI 근거 문장 표시)을 확인했고, 직후 Render 최근 1시간 로그에 `no matching X-Edge-Secret` 경고가 **없었습니다.** 시크릿이 일치하는 것으로 판단합니다. 단, 시크릿 값을 직접 대조하지는 않았고 경고가 10분에 한 번만 남는다는 점은 감안했습니다. |

- 로그 검색이 동작하는지는 `Started QuizApplication` 검색으로 확인했습니다(7일간 8건).
- 이 점검은 AI 채점 트래픽이 거의 없는 시기의 스냅샷입니다. 서술형 콘텐츠가 늘어 사용이 생기면 같은 조회를 반복합니다.
