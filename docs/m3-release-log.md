# M3 배포 기록

## 2026-12-19: 최소 완료선 (OAuth2 + JPA·DB) 배포

- 배포: PR #23(dev → main) 병합, Render 자동 재배포. CodeRabbit 무료 리뷰 한도 도달로 리뷰 없이 병합(사용자 지시).
- 기대값: `inserted=40`, `updated=0`, `deactivated=0`
- 실제값(Render 로그, 2026-12-18T17:49:28Z): `content seeded: SeedResult[inserted=40, updated=0, unchanged=20, deactivated=0]` → **일치**
- `GET /api/categories`: `auth`에 `oauth2`가 추가되고 `jpa-db`(영속성 컨텍스트, N+1 문제, 트랜잭션)가 나타남.
- 결과: **최소 완료선 도달.**

### 이후 결정 (Task 5 Step 2)

- Spring 핵심 진행 여부: (미정)
- 서술형 편차 측정: 14문항 먼저 / 18문항 대기 (미정)
