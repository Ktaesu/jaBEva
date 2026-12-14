# jaBEva (Java/Spring + Next.js PWA)

정처기 등 개념 학습용 퀴즈 PWA. 문제 콘텐츠는 저장소의 `content/`에 두고, 백엔드가 기동 시 PostgreSQL에 시드합니다.

## 구조

- `backend/` - Spring Boot 4 (JDK 25, Gradle, 패키지 `app.quiz`), `Dockerfile` 포함
- `frontend/` - Next.js 16 PWA (`/api/*`를 백엔드로 rewrite)
- `content/` - 문제 콘텐츠 (CI에서 `RealContentValidationTest`로 검증)
- `docs/` - 설계 문서와 배포 문서

## 실행

백엔드 테스트 (Testcontainers 사용, Docker 필요):

```bash
cd backend
./gradlew test
```

프론트엔드:

```bash
cd frontend
npm ci
npm test
npm run build && npm run start   # BACKEND_URL은 src/proxy.ts가 요청 시점에 읽음 (frontend/.env.example 참고)
```

서술형 AI 채점(M2)을 로컬에서 쓰려면 `backend/.env`를 만듭니다. 키가 없어도 앱은 정상 동작하고, AI 채점 요청은 자가 채점으로 전환됩니다.

```bash
cd backend
cp .env.example .env   # GEMINI_API_KEY= 뒤에 Google AI Studio에서 발급한 키를 적는다
```

`.env`는 gitignore 대상이라 커밋되지 않습니다(`.env.example`만 커밋). 8080/5432 포트를 다른 서비스가 쓰고 있으면 백엔드는 `PORT=8081`, DB는 다른 포트로 띄웁니다.

## 라이선스

- 코드: [MIT](LICENSE)
- 문제 콘텐츠(`content/`): [CC BY-NC 4.0](content/LICENSE.md)

## 문서

- 배포: [docs/deploy.md](docs/deploy.md)
- 설계: [docs/superpowers/specs/2026-12-08-java-backend-quiz-app-design.md](docs/superpowers/specs/2026-12-08-java-backend-quiz-app-design.md)
