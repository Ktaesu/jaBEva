---
id: oauth2-basic-002
keyword: oauth2
level: basic
type: choice
choices:
  - id: a
    text: "Resource Owner"
  - id: b
    text: "Client"
  - id: c
    text: "Resource Server"
  - id: d
    text: "Authorization Server"
correct: c
---
# 문제
OAuth 2.0의 네 가지 역할 중, 보호된 리소스를 호스팅하며 액세스 토큰을 확인해 리소스 요청에 응답하는 서버를 가리키는 것은?

# 해설
OAuth 2.0은 네 역할로 구성된다. Resource Owner는 리소스에 대한 접근을 허용할 수 있는 주체(보통 사용자)이고, Client는 사용자를 대신해 리소스를 요청하는 애플리케이션이다.
Authorization Server는 사용자를 인증하고 승인을 받은 뒤 액세스 토큰을 **발급**하는 서버이며, Resource Server는 그 토큰을 받아 보호된 리소스(API)를 **제공**하는 서버다.
토큰을 발급하는 쪽(Authorization Server)과 토큰으로 API를 제공하는 쪽(Resource Server)을 혼동하기 쉽다.
