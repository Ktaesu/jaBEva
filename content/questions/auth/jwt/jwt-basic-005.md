---
id: jwt-basic-005
keyword: jwt
level: basic
type: choice
choices:
  - id: a
    text: "Authentication: Token <JWT>"
  - id: b
    text: "Authorization: Bearer <JWT>"
  - id: c
    text: "Set-Cookie: Bearer <JWT>"
  - id: d
    text: "X-Session-Id: <JWT>"
correct: b
---
# 문제
REST API에서 클라이언트가 Access Token(JWT)을 HTTP 요청 헤더로 보낼 때 가장 널리 쓰이는 표준 형식은?

# 해설
OAuth 2.0 Bearer Token 사용 방식(RFC 6750)에 따라 `Authorization: Bearer <토큰>` 형식이 가장 널리 쓰인다. 서버(예: Spring Security 필터)는 이 헤더에서 `Bearer ` 접두사 뒤의 문자열을 꺼내 검증한다.
헤더 이름은 의미상 "인증"이지만 HTTP 표준 헤더 이름은 `Authorization`이며, `Authentication`이라는 이름의 표준 헤더는 없다(`Authentication-Info`처럼 이름이 비슷한 표준 헤더는 서버가 보내는 응답 헤더다). `Set-Cookie`는 서버가 응답으로 쿠키를 내려줄 때 쓰는 응답 헤더이므로 요청 헤더가 아니다.
참고로 토큰을 쿠키에 담아 보내는 설계도 있으며, 어느 방식을 쓸지는 XSS·CSRF 대응 전략에 따라 달라진다.
