---
id: session-vs-token
category: auth
name: 세션 vs 토큰 인증
order: 2
---
**세션 기반 인증**은 로그인에 성공하면 서버가 사용자 상태를 세션 저장소(서버 메모리, Redis, DB 등)에 저장하고, 클라이언트에는 세션 ID만 쿠키로 내려준다. 서블릿 컨테이너(Tomcat 등)의 기본 세션 쿠키 이름은 `JSESSIONID`이다.
서버가 상태를 가지므로(stateful) 세션을 삭제하면 즉시 로그아웃시킬 수 있지만, 서버를 여러 대로 늘리면 sticky session이나 Redis 같은 공유 세션 저장소(예: Spring Session)가 필요하다.

**토큰 기반 인증**(대표적으로 JWT)은 서버가 서명한 토큰 자체에 인증 정보를 담아 클라이언트가 보관하고, 요청마다 `Authorization: Bearer` 헤더 등으로 보낸다. 서버는 서명만 검증하면 되므로(stateless) 수평 확장이 쉽지만, 만료 전 무효화가 어렵고 토큰 크기가 세션 ID보다 크다.

보안 측면에서 쿠키는 브라우저가 자동으로 전송하므로 CSRF 대책(SameSite 속성, CSRF 토큰)이 필요하고, JavaScript로 접근 가능한 곳(localStorage 등)에 둔 토큰은 XSS에 노출된다. 쿠키에는 `HttpOnly`, `Secure`, `SameSite` 속성을 함께 고려한다.
