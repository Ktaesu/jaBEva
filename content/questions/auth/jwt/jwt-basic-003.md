---
id: jwt-basic-003
keyword: jwt
level: basic
type: choice
choices:
  - id: a
    text: "토큰이 발급된 시각"
  - id: b
    text: "토큰의 주체(보통 사용자 식별자)"
  - id: c
    text: "토큰의 만료 시각"
  - id: d
    text: "토큰을 발급한 주체(발급자)"
correct: c
---
# 문제
JWT의 등록된 클레임(registered claim) 중 `exp`가 나타내는 것은?

# 해설
`exp`(expiration time)는 토큰의 만료 시각으로, 이 시각 이후에는 토큰을 받아들이지 않아야 한다. 값은 1970-01-01 UTC 기준 **초** 단위의 NumericDate로 표현한다.
발급 시각은 `iat`(issued at), 주체는 `sub`(subject), 발급자는 `iss`(issuer)이다. 특히 `iat`와 `exp`는 둘 다 시각 값이라 헷갈리기 쉬운데, `iat`는 "언제 만들었는가", `exp`는 "언제까지 유효한가"를 뜻한다.
