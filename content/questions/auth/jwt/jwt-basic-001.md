---
id: jwt-basic-001
keyword: jwt
level: basic
type: choice
choices:
  - id: a
    text: "Header.Payload.Signature"
  - id: b
    text: "Header.Body.Footer"
  - id: c
    text: "Key.Payload.Hash"
  - id: d
    text: "Header.Payload.Cookie"
correct: a
---
# 문제
JWT(JSON Web Token)의 구조로 올바른 것은?

# 해설
JWT는 `Header.Payload.Signature` 세 부분을 각각 Base64URL로 인코딩해 점(`.`)으로 연결한 문자열이다.
Header에는 서명 알고리즘 등 메타데이터가, Payload에는 클레임이, Signature에는 위변조 검증용 서명이 들어 있다.
`Header.Body.Footer`처럼 HTTP 메시지나 문서 구조를 연상시키는 이름은 JWT 표준에 없는 용어이고, 쿠키는 토큰을 전달하는 수단 중 하나일 뿐 토큰 구조의 일부가 아니다.
