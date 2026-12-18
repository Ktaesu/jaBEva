---
id: oauth2-basic-004
keyword: oauth2
level: basic
type: choice
choices:
  - id: a
    text: "LDAP"
  - id: b
    text: "OpenID Connect(OIDC)"
  - id: c
    text: "CORS"
  - id: d
    text: "JWS"
correct: b
---
# 문제
OAuth 2.0은 인가(Authorization) 프레임워크이고 사용자 인증(로그인)은 정의하지 않는다. OAuth 2.0 위에 ID 토큰 등을 추가해 사용자 신원 확인(인증)을 표준화한 계층은?

# 해설
OpenID Connect(OIDC)는 OAuth 2.0 위에 올라가는 신원 계층으로, 인증 결과를 담은 ID Token(JWT 형식)과 사용자 정보를 얻는 UserInfo 엔드포인트를 정의한다.
"구글로 로그인" 같은 소셜 로그인은 대부분 OIDC로 구현된다. 액세스 토큰만으로는 "이 토큰을 누가 어떤 방식으로 인증했는가"를 클라이언트가 알 수 있게 표준화되어 있지 않다.
LDAP은 디렉터리 접근 프로토콜, CORS는 브라우저의 교차 출처 요청 정책, JWS는 서명된 JSON 데이터 형식이라 역할이 다르다.
