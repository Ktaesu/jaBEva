# M3 배포 기록

## 2026-12-19: 최소 완료선 (OAuth2 + JPA·DB) 배포

- 배포: PR #23(dev → main) 병합, Render 자동 재배포. CodeRabbit 무료 리뷰 한도 도달로 리뷰 없이 병합(사용자 지시).
- 기대값: `inserted=40`, `updated=0`, `deactivated=0`
- 실제값(Render 로그, 2026-12-18T17:49:28Z): `content seeded: SeedResult[inserted=40, updated=0, unchanged=20, deactivated=0]` → **일치**
- `GET /api/categories`: `auth`에 `oauth2`가 추가되고 `jpa-db`(영속성 컨텍스트, N+1 문제, 트랜잭션)가 나타남.
- 결과: **최소 완료선 도달.**

### 이후 결정 (Task 5 Step 2)

- Spring 핵심 진행 여부: **진행** (2026-12-21 사용자 결정).
- 서술형 편차 측정: **18문항 기준으로 한 번만** (Spring 핵심 완료 후, 2026-12-21 사용자 결정). 실행 직전에 무료 Gemini 한도 사용 여부를 다시 묻는다.

## 2026-12-21: Spring 핵심 (IoC·DI, AOP, Bean 생명주기) 배포

- 콘텐츠 PR #25(dev) 병합 후 CodeRabbit 리뷰 인라인 8건(Minor)을 반영(같은 PR).
- 배포 PR #26(dev → main): CodeRabbit이 13건(Minor)을 추가로 지적했고 PR #27(dev)로 전부 반영한 뒤 **재리뷰 없이 병합**(사용자 지시, 무료 리뷰 한도 소진). 같은 날 병합: 2026-12-21T11:57:15Z.
- 기대값: `inserted=30`, `updated=0`, `unchanged=60`, `deactivated=0`
- 실제값(Render 로그, 2026-12-21T11:59:47Z): `content seeded: SeedResult[inserted=30, updated=0, unchanged=60, deactivated=0]` → **일치**
- `GET /api/categories`: `spring-core`(Spring 핵심)에 `ioc-di`, `aop`, `bean-lifecycle`이 나타남.
- 결과: MVP 9키워드 완성(auth 3, jpa-db 3, spring-core 3), 문제 90개.
