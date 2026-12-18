---
id: oauth2-inter-003
keyword: oauth2
level: intermediate
type: short
accepted:
  - client_credentials
  - client credentials
  - client-credentials
  - client_credentials grant
  - client credentials grant
  - Client Credentials Grant
  - client_credentials 방식
  - client credentials 방식
  - 클라이언트 크리덴셜
  - 클라이언트 크리덴셜 방식
  - 클라이언트 자격 증명
  - 클라이언트 자격 증명 방식
  - grant_type=client_credentials
  - client credentials grant type
  - 클라이언트 크리덴셜 그랜트
  - 클라이언트 크리덴셜 grant
---
# 문제
사용자의 개입 없이, 클라이언트(백엔드 서비스 등)가 자기 자신의 자격으로 직접 액세스 토큰을 발급받는 서버 간(M2M) 통신용 grant 방식의 이름은? (토큰 요청의 `grant_type` 값)

# 해설
Client Credentials grant(`grant_type=client_credentials`)는 클라이언트가 자신의 `client_id`와 `client_secret`(또는 그에 준하는 클라이언트 인증 수단)으로 토큰 엔드포인트에 요청해 액세스 토큰을 받는 방식이다.
Resource Owner(사용자)가 관여하지 않으므로, 사용자 데이터가 아니라 클라이언트 자신이 소유하거나 사전에 권한을 받은 리소스에 접근하는 서버 간 통신에 쓴다. 클라이언트 인증이 가능한 confidential client만 사용한다(RFC 6749 §4.4).
사용자를 대신해 접근하는 경우에는 Authorization Code 같은 다른 방식을 써야 한다.
