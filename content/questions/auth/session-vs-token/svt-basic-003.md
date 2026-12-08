---
id: svt-basic-003
keyword: session-vs-token
level: basic
type: choice
choices:
  - id: a
    text: "HTTPS 연결에서만 쿠키가 전송된다"
  - id: b
    text: "다른 사이트에서 시작된 요청에는 쿠키가 전송되지 않는다"
  - id: c
    text: "쿠키 값이 브라우저에서 자동으로 암호화되어 저장된다"
  - id: d
    text: "JavaScript(`document.cookie` 등)로 쿠키를 읽을 수 없다"
correct: d
---
# 문제
세션 ID나 토큰을 담는 쿠키에 `HttpOnly` 속성을 지정했을 때의 효과로 옳은 것은?

# 해설
`HttpOnly` 쿠키는 HTTP 요청에는 정상적으로 포함되지만, 페이지의 JavaScript에서는 접근할 수 없다. 따라서 XSS 취약점이 있더라도 스크립트로 쿠키 값을 읽어 외부로 빼돌리는 것을 막는 데 도움이 된다(XSS 자체를 막아 주지는 않는다).
"HTTPS에서만 전송된다"는 `Secure` 속성의 효과이고, "다른 사이트에서 시작된 요청에 전송하지 않는다"는 `SameSite` 속성이 제어하는 동작이다. 세 속성은 서로 다른 위협을 다루므로 함께 쓰는 경우가 많다.
