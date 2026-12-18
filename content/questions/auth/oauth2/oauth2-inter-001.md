---
id: oauth2-inter-001
keyword: oauth2
level: intermediate
type: short
accepted:
  - PKCE
  - Proof Key for Code Exchange
  - Proof-Key-for-Code-Exchange
  - PKCE 확장
  - PKCE(Proof Key for Code Exchange)
---
# 문제
인가 코드가 중간에서 탈취되더라도 토큰으로 교환하지 못하도록, 클라이언트가 만든 `code_verifier`와 그 해시인 `code_challenge`를 사용하는 OAuth 2.0 확장의 약칭(영문 4글자)은?

# 해설
PKCE(Proof Key for Code Exchange, RFC 7636, "픽시"라고 읽는다)는 인가 요청에 `code_challenge`를 담아 보내고, 토큰 요청에서 원본인 `code_verifier`를 제출하게 한다. 인가 서버는 verifier를 다시 해시해 처음 받은 challenge와 비교하므로, 인가 코드만 훔친 공격자는 verifier를 몰라 토큰을 받을 수 없다.
원래는 시크릿을 안전하게 보관할 수 없는 모바일·SPA 같은 public client를 위해 만들어졌지만, RFC 9700은 public client에는 PKCE를 반드시 사용하도록(MUST), confidential client에도 사용하도록 권장한다(RECOMMENDED).
