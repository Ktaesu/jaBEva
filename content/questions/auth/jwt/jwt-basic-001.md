---
id: jwt-basic-001
keyword: jwt
level: basic
type: choice
choices:
  - id: a
    text: Header.Payload.Signature
  - id: b
    text: Header.Body.Footer
  - id: c
    text: Key.Payload.Hash
  - id: d
    text: Header.Payload.Cookie
correct: a
---
# 문제
JWT(JSON Web Token)의 구조로 올바른 것은?

# 해설
JWT는 `Header.Payload.Signature` 세 부분을 Base64URL로 인코딩해 점(`.`)으로 연결한 문자열이다.
Header에는 서명 알고리즘 등 메타데이터가, Payload에는 클레임이, Signature에는 위변조 검증용 서명이 들어 있다.
