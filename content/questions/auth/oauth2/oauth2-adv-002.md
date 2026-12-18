---
id: oauth2-adv-002
keyword: oauth2
level: advanced
type: essay
rubric:
  - point: "Implicit grant와 Resource Owner Password Credentials grant를 쓰지 않는 이유(토큰의 브라우저 노출, 비밀번호의 클라이언트 노출 등)를 설명한다"
    weight: 30
  - point: "redirect URI를 문자열 정확 일치로 검증해 인가 코드·토큰 유출(오픈 리다이렉트)을 막아야 한다고 설명한다"
    weight: 25
  - point: "액세스 토큰의 scope·수명·대상(audience)을 최소화하고, 필요하면 sender-constrained 토큰(mTLS, DPoP 등)을 쓴다고 설명한다"
    weight: 25
  - point: "public client의 Refresh Token을 sender-constrained 하거나 회전(rotation)해 탈취에 대비한다고 설명한다"
    weight: 20
---
# 문제
OAuth 2.0을 실제 서비스에 적용할 때 흔한 보안 위협과 그에 대한 대응을 설명해 주세요. 특히 더 이상 권장되지 않는 grant 방식과 그 이유, redirect URI·토큰 관리 측면의 대책을 포함해 주세요.

# 해설
OAuth 2.0 보안 모범 사례인 RFC 9700은 다음을 권고한다. Resource Owner Password Credentials grant는 사용하지 않아야 한다(MUST NOT). 클라이언트가 사용자의 비밀번호를 직접 다루게 되어 노출 지점이 늘기 때문이다. Implicit grant(및 액세스 토큰을 인가 응답으로 바로 발급하는 방식)는 토큰이 URL을 거쳐 브라우저 기록·로그·Referer 등으로 새어 나갈 수 있어 사용하지 않기를 권고한다(SHOULD NOT). 대안은 Authorization Code + PKCE다.
인가 서버는 redirect URI를 사전 등록된 값과 **정확한 문자열 일치**로 비교해야 한다(MUST, 네이티브 앱의 loopback 포트 예외 있음). 부분 일치나 와일드카드를 허용하면 공격자가 자신의 URI로 인가 코드나 토큰을 받아갈 수 있다.
액세스 토큰은 scope를 최소화하고, 수명을 짧게 하며, 특정 리소스 서버(audience)로 제한하는 것이 좋다. 탈취당해도 쓸 수 없게 토큰을 클라이언트 키에 묶는 sender-constrained 방식(mTLS, DPoP)도 있다. public client의 Refresh Token은 sender-constrained 하거나 회전(rotation)으로 보호해야 한다(MUST).

# 모범답안
먼저 더 이상 권장되지 않는 방식이 있습니다. Resource Owner Password Credentials grant는 클라이언트가 사용자의 비밀번호를 직접 받아 인가 서버에 전달하므로 비밀번호가 인가 서버 외의 곳에도 노출되어 쓰지 않아야 합니다. Implicit grant는 액세스 토큰이 인가 응답 URL에 실려 브라우저 기록, 로그, Referer 등으로 유출되기 쉬워서 권장되지 않고, SPA나 모바일에서도 Authorization Code + PKCE를 사용합니다.

두 번째는 redirect URI 검증입니다. 인가 서버는 사전 등록한 redirect URI와 문자열이 정확히 일치할 때만 허용해야 합니다. 와일드카드나 부분 일치를 허용하면 오픈 리다이렉트 등을 통해 공격자 서버로 인가 코드나 토큰이 전달될 수 있습니다.

세 번째는 토큰 관리입니다. 액세스 토큰은 scope를 필요한 만큼만 부여하고 수명을 짧게 하며, 대상 리소스 서버(audience)를 제한합니다. 탈취된 토큰을 못 쓰게 하려면 mTLS나 DPoP 같은 sender-constrained 토큰을 사용할 수 있습니다. 시크릿이 없는 public client의 Refresh Token은 sender-constrained 하거나, 사용할 때마다 새 토큰으로 교체하는 회전(rotation)으로 탈취에 대비합니다.
