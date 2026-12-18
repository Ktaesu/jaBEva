---
id: oauth2-basic-003
keyword: oauth2
level: basic
type: choice
choices:
  - id: a
    text: "액세스 토큰"
  - id: b
    text: "사용자의 비밀번호"
  - id: c
    text: "리프레시 토큰"
  - id: d
    text: "인가 코드(authorization code)"
correct: d
---
# 문제
Authorization Code 방식에서 사용자가 인가 서버에서 접근을 승인하면, 인가 서버가 리다이렉트를 통해 클라이언트에 가장 먼저 전달하는 값은?

# 해설
Authorization Code 방식에서는 사용자의 승인 후 인가 서버가 짧은 수명의 일회용 **인가 코드**를 클라이언트의 리다이렉트 URI로 전달한다.
클라이언트는 이 코드를 토큰 엔드포인트로 보내 액세스 토큰(필요하면 리프레시 토큰도)으로 교환한다. 이렇게 하면 액세스 토큰이 브라우저 주소창이나 방문 기록을 거치지 않고, 클라이언트와 인가 서버 사이의 직접 통신으로만 전달된다.
사용자의 비밀번호는 클라이언트에 전달되지 않는다는 점이 OAuth 2.0의 핵심이다.
