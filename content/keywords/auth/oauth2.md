---
id: oauth2
category: auth
name: OAuth2
order: 3
---
OAuth 2.0(RFC 6749)은 사용자가 비밀번호를 넘기지 않고도 제3자 애플리케이션에 자신의 리소스 접근 권한을 제한적으로 위임하게 해 주는 인가(Authorization) 프레임워크다. 인증(로그인)을 정의하지는 않으며, 인증이 필요하면 그 위에 올라가는 OpenID Connect를 쓴다.

- 역할: Resource Owner(사용자), Client(앱), Authorization Server(토큰 발급), Resource Server(API 제공)
- 대표 흐름은 Authorization Code다. 사용자가 승인하면 클라이언트가 일회용 인가 코드를 받고, 이를 토큰 엔드포인트에서 액세스 토큰으로 교환한다. 특히 시크릿을 보관할 수 없는 public client는 PKCE(RFC 7636)를 반드시 써야 하고(RFC 9700), confidential client에도 권장된다. PKCE는 인가 코드 탈취·주입을 막는다.
- 서버 간 통신에는 Client Credentials grant를 쓴다. 사용자 비밀번호를 클라이언트가 받는 ROPC grant는 쓰지 말고, Implicit grant도 피하라는 것이 RFC 9700의 권고다.
- redirect URI는 사전 등록한 값과 정확히 일치할 때만 허용하고, 토큰은 scope·수명을 최소화한다.
