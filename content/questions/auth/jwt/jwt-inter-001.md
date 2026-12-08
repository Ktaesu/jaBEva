---
id: jwt-inter-001
keyword: jwt
level: intermediate
type: short
accepted:
  - HS256
  - HMAC SHA256
  - HMAC-SHA256
---
# 문제
JWT를 비밀키 하나로 HMAC-SHA256 방식으로 서명할 때, Header의 `alg` 값으로 쓰는 표준 알고리즘 이름은?

# 해설
`HS256`은 HMAC과 SHA-256을 사용하는 대칭키 서명 알고리즘이다. 서명과 검증에 같은 비밀키를 사용한다.
반면 `RS256`은 RSA 개인키로 서명하고 공개키로 검증하는 비대칭키 방식이다.
