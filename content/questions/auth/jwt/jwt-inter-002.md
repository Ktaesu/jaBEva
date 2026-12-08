---
id: jwt-inter-002
keyword: jwt
level: intermediate
type: short
accepted:
  - Base64URL
  - Base64-URL
  - Base64URL 인코딩
  - Base64URL encoding
  - URL-safe Base64
  - URL safe Base64
  - URL-safe Base64 인코딩
  - URL safe Base64 인코딩
  - Base64 URL-safe
  - Base64 URL safe
  - URL 안전 Base64
  - 베이스64URL
  - 베이스64URL 인코딩
  - 베이스64 URL-safe
  - URL-safe 베이스64
---
# 문제
JWT의 Header·Payload·Signature는 URL이나 HTTP 헤더에 그대로 넣어도 문제가 없도록, 일반 Base64에서 `+`, `/`를 다른 문자로 바꾸고 패딩(`=`)을 생략한 인코딩 방식으로 인코딩된다. 이 인코딩 방식의 이름은?

# 해설
JWT의 각 부분은 Base64URL로 인코딩된다. Base64URL은 일반 Base64의 `+`를 `-`로, `/`를 `_`로 바꾸고, JWT에서는 끝의 패딩 `=`도 생략한다.
일반 Base64(`Base64`만 쓴 답)는 `+`, `/`, `=`가 URL에서 특별한 의미를 가지므로 JWT가 쓰는 방식과 다르다. 그래서 이 문제의 정답으로 인정하지 않는다.
인코딩은 누구나 되돌릴 수 있으므로 보안 수단이 아니라는 점도 함께 기억해 두자.
