---
id: oauth2-adv-001
keyword: oauth2
level: advanced
type: essay
rubric:
  - point: "Authorization Code 흐름의 단계(인가 요청 → 사용자 승인 → 리다이렉트로 인가 코드 전달 → 토큰 엔드포인트에서 코드를 액세스 토큰으로 교환)를 설명한다"
    weight: 25
  - point: "PKCE의 동작(code_verifier 생성, 해시한 code_challenge를 인가 요청에 포함, 토큰 요청에서 code_verifier 제출·서버 검증)을 설명한다"
    weight: 30
  - point: "인가 코드가 탈취되어도 code_verifier를 모르면 토큰으로 교환할 수 없다는 방어 원리를 설명한다"
    weight: 25
  - point: "redirect URI 사전 등록·정확 일치 검증이나 state 파라미터 같은 추가 방어 수단을 언급한다"
    weight: 20
---
# 문제
SPA나 모바일 앱처럼 클라이언트 시크릿을 안전하게 보관할 수 없는 클라이언트가 Authorization Code 방식을 쓸 때 PKCE가 필요한 이유는 무엇인가요? 인가 코드 흐름과 PKCE의 동작 원리, 그리고 PKCE가 막아 주는 공격을 설명해 주세요.

# 해설
Authorization Code 방식은 인가 코드를 리다이렉트(브라우저·OS를 거치는 경로)로 전달한다. 모바일에서는 다른 앱이 같은 커스텀 URI 스킴을 가로채거나, 브라우저 기록·로그·Referer를 통해 코드가 새어 나갈 수 있다. 시크릿이 없는 public client는 코드만 가지면 누구나 토큰으로 교환할 수 있으므로 이를 막을 수단이 필요하다.
PKCE(RFC 7636)는 클라이언트가 요청마다 무작위 `code_verifier`를 만들고, 그 SHA-256 해시를 Base64URL로 인코딩한 `code_challenge`(`code_challenge_method=S256`)를 인가 요청에 실어 보낸다. 토큰 요청에서 `code_verifier` 원문을 제출하면 인가 서버가 해시를 다시 계산해 처음 받은 challenge와 비교한다. 코드만 훔친 공격자는 verifier가 없어 교환에 실패한다.
RFC 9700은 public client에는 PKCE를 필수(MUST)로, confidential client에는 권장(RECOMMENDED)으로 규정하며, 인가 코드 주입(injection) 공격 방어에도 쓰인다. redirect URI는 사전 등록한 값과 문자열이 정확히 일치할 때만 허용해야 한다. `state`는 CSRF 방어에 쓰이는데, PKCE가 같은 효과를 보장하는 경우에는 대체할 수 있다.

# 모범답안
Authorization Code 흐름에서는 클라이언트가 사용자를 인가 서버로 보내 로그인과 동의를 받고, 인가 서버는 리다이렉트 URI로 일회용 인가 코드를 전달합니다. 클라이언트는 이 코드를 토큰 엔드포인트로 보내 액세스 토큰으로 교환합니다. 코드는 브라우저나 OS 경로를 거쳐 전달되기 때문에, 시크릿이 없는 SPA·모바일 앱에서는 다른 앱이나 공격자가 코드를 가로채 직접 토큰으로 교환할 위험이 있습니다.

PKCE는 이를 막기 위해 요청마다 무작위 문자열 code_verifier를 만들고, 그 SHA-256 해시(Base64URL)인 code_challenge를 인가 요청에 포함해 보냅니다. 인가 서버는 challenge를 인가 코드와 묶어 저장합니다. 이후 토큰 요청에서 클라이언트가 code_verifier 원문을 보내면 서버가 해시해 저장된 challenge와 비교하고, 일치할 때만 토큰을 발급합니다. 따라서 인가 코드를 훔친 공격자도 verifier를 모르면 토큰을 받을 수 없습니다.

여기에 redirect URI를 사전 등록한 값과 정확히 일치할 때만 허용하고, state(또는 PKCE)로 CSRF를 막는 방어를 함께 적용합니다.
