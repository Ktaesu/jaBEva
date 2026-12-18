---
id: oauth2-basic-005
keyword: oauth2
level: basic
type: choice
choices:
  - id: a
    text: "Authorization Code (+ PKCE)"
  - id: b
    text: "Client Credentials"
  - id: c
    text: "Resource Owner Password Credentials"
  - id: d
    text: "Refresh Token"
correct: c
---
# 문제
OAuth 2.0 보안 모범 사례(RFC 9700)가 "사용해서는 안 된다(MUST NOT)"고 명시한 grant 방식은?

# 해설
RFC 9700은 Resource Owner Password Credentials(ROPC) grant를 사용하지 말라고 한다. 사용자의 비밀번호를 클라이언트가 직접 받아 인가 서버에 전달하므로 자격 증명이 인가 서버 외의 곳에도 노출되고, 사용자가 인가 서버 아닌 곳에 비밀번호를 입력하는 습관도 생기기 때문이다.
Implicit grant(액세스 토큰을 인가 응답으로 바로 발급)도 토큰 유출 위험 때문에 사용하지 않기를 권고한다(SHOULD NOT). 반면 Authorization Code(+PKCE), Client Credentials, Refresh Token은 용도에 맞게 계속 쓰이는 방식이다.
