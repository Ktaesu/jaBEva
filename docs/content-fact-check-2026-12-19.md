# OAuth2 콘텐츠 사실 검수 (2026-12-19)

기준 문서: RFC 6749, RFC 7636, RFC 9700, OpenID Connect Core 1.0 (OAuth 2.1은 IETF 초안이라 기준으로 쓰지 않음).
방법: 하위 에이전트가 rfc-editor.org / openid.net 원문을 조회해 판정. 한계: 조회 도구가 페이지를 요약해 앞 10만 자만 읽었고, RFC 9700 인용은 요약 기반이므로 검토자가 핵심 문구(§2.1.1, §2.1.2, §2.4)를 한 번 더 확인하면 좋다.

| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 oauth2 | NEEDS EDIT | PKCE가 시크릿 없는 클라이언트 전용처럼 읽힘 | RFC 9700 §2.1.1 | public은 MUST, confidential은 권장으로 수정 (반영) |
| oauth2-basic-001 | CORRECT | OAuth 2.0은 비밀번호 공유 없이 접근 권한을 위임하는 인가 프레임워크 | RFC 6749 §1 | 없음 |
| oauth2-basic-002 | CORRECT | Resource Server는 보호된 리소스를 제공, 토큰 발급은 Authorization Server | RFC 6749 §1.1 | 없음 |
| oauth2-basic-003 | CORRECT | 인가 코드가 리다이렉트로 먼저 전달되고 토큰 엔드포인트에서 교환 | RFC 6749 §4.1 | 없음 |
| oauth2-basic-004 | CORRECT | OIDC는 OAuth 2.0 위의 신원 계층(ID Token) | OIDC Core §1 | 없음 |
| oauth2-basic-005 | CORRECT | ROPC만 MUST NOT, Implicit는 SHOULD NOT | RFC 9700 §2.4, §2.1.2 | 없음 |
| oauth2-inter-001 | NEEDS EDIT | "모든 클라이언트에 권장" 표현이 부정확 | RFC 9700 §2.1.1 | MUST/RECOMMENDED 구분으로 수정 (반영) |
| oauth2-inter-002 | CORRECT | S256 정의, plain은 S256 불가 시에만 | RFC 7636 §4.2 | 없음 |
| oauth2-inter-003 | CORRECT | `client_credentials`, 허용 답안 목록이 좁음 | RFC 6749 §4.4 | 허용 답안 4개 추가, 해설에 confidential client 명시 (반영) |
| oauth2-adv-001 | NEEDS EDIT | 같은 "모든 클라이언트 권장" 표현 | RFC 9700 §2.1.1 | 수정 (반영). 루브릭·모범답안은 유지 |
| oauth2-adv-002 | CORRECT | ROPC·Implicit, redirect URI 정확 일치, 토큰 최소화, 리프레시 토큰 보호 | RFC 9700 §2.4, §2.1.2, §2.1, §4.14 | 없음. Implicit 유출 경로(URL·기록·Referer) 설명은 §4.1·4.2·4.3 교차 참조 |
