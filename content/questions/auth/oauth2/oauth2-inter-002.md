---
id: oauth2-inter-002
keyword: oauth2
level: intermediate
type: short
accepted:
  - S256
  - code_challenge_method=S256
  - code_challenge_method = S256
  - S256 방식
---
# 문제
PKCE에서 `code_challenge`를 만들 때, `BASE64URL(SHA256(code_verifier))` 변환을 뜻하는 `code_challenge_method` 파라미터의 값은? (변환 없이 verifier를 그대로 쓰는 `plain`이 아닌 권장 방식)

# 해설
`code_challenge_method=S256`은 `code_challenge = BASE64URL-ENCODE(SHA256(ASCII(code_verifier)))`로 계산한다는 뜻이다(RFC 7636).
`plain`은 verifier를 그대로 challenge로 쓰는 방식이라, 인가 요청이 가로채이면 verifier까지 함께 노출되어 PKCE의 의미가 사라진다. 따라서 S256을 지원하는 클라이언트는 반드시 S256을 써야 하고, plain은 S256을 쓸 수 없는 예외적인 경우에만 허용된다.
