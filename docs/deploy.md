# 배포 가이드 (Neon + Render + Vercel)

설계 문서 §12(배포와 운영)의 실행 절차입니다. 아래 "수동 절차"는 계정 생성이 필요하므로 사람이 직접 수행합니다.

## 1. 구성 요약

```
모바일 브라우저(PWA) -> Vercel (Next.js, /api/* rewrite) -> Render (Spring Boot, Docker) -> Neon (PostgreSQL)
```

- 프론트엔드: Vercel. `/api/*` 요청을 `BACKEND_URL`로 rewrite 합니다.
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
| 프론트엔드 | `BACKEND_URL` | Render 서비스 URL (예: `https://<service>.onrender.com`). **빌드 시점** 변수: rewrite가 빌드 결과에 고정되므로 변경 후 재배포(재빌드) 필요 |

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
   - Environment Variable: `BACKEND_URL` = Render 서비스 URL (빌드 시점 변수이므로 첫 배포 전에 설정). Production뿐 아니라 **Preview** 환경에도 같은 변수를 설정해야 합니다(없으면 Preview 배포가 localhost로 rewrite 됨).
   - 배포 후 사이트에서 `/api/health`가 프록시되어 200인지 확인합니다.
5. **PWA 설치 확인(모바일)**: 모바일 브라우저로 Vercel URL에 접속해 홈 화면에 추가하고, 초급 문제 풀이가 되는지 확인합니다.
   - Android Chrome: 메뉴 > 앱 설치 / 홈 화면에 추가
   - iOS Safari: 공유 > 홈 화면에 추가

## 5. 운영 메모

- **콜드 스타트**: 무료 인스턴스가 슬립 상태면 첫 요청에 30~60초가 걸릴 수 있습니다 [확인 필요: JVM 콜드 스타트는 더 길 수 있으므로 첫 배포 후 실측]. 앱은 이때 깨우는 중(wake-up) 화면을 보여줍니다.
- **중복 인스턴스 기동**: 배포 중 Render 인스턴스 둘이 동시에 기동하면 한쪽이 시드 insert에서 충돌해 실패 후 재시작될 수 있습니다. 알려진 현상이며 무해합니다(재시작 후 정상).
- **콘텐츠 갱신**: `content/` 변경이 main에 반영되면 경로 필터에 의해 Render가 재배포되고, 기동 시 시드가 갱신됩니다.
