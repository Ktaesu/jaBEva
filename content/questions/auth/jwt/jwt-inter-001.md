---
id: jwt-inter-001
keyword: jwt
level: intermediate
type: short
accepted:
  - HS256
  - HMAC SHA256
  - HMAC-SHA256
  - HMAC SHA-256
  - HMAC-SHA-256
---
# 문제
JWT를 비밀키 하나로 HMAC-SHA256 방식으로 서명할 때, Header의 `alg` 값으로 쓰는 표준 알고리즘 이름은?

# 해설
`HS256`은 HMAC과 SHA-256을 사용하는 대칭키 서명 알고리즘이다(RFC 7518). 서명과 검증에 같은 비밀키를 사용하므로, 검증하는 모든 서버가 비밀키를 공유해야 한다.
반면 `RS256`은 RSA 개인키로 서명하고 공개키로 검증하는 비대칭키 방식이라, 발급 서버만 개인키를 갖고 다른 서비스는 공개키만으로 검증할 수 있다.
