---
id: svt-basic-002
keyword: session-vs-token
level: basic
type: choice
choices:
  - id: a
    text: "JSESSIONID"
  - id: b
    text: "PHPSESSID"
  - id: c
    text: "connect.sid"
  - id: d
    text: "SPRING_TOKEN"
correct: a
---
# 문제
Tomcat 같은 서블릿 컨테이너(그리고 별도 설정이 없는 Spring Boot 웹 애플리케이션)가 HTTP 세션 ID를 담는 데 사용하는 기본 쿠키 이름은?

# 해설
서블릿 컨테이너의 기본 세션 쿠키 이름은 `JSESSIONID`이다. Spring Boot에서는 `server.servlet.session.cookie.name` 속성으로 이름을 바꿀 수 있다.
`PHPSESSID`는 PHP의 기본 세션 쿠키 이름이고, `connect.sid`는 Node.js Express의 `express-session` 미들웨어 기본값이다. 둘 다 실제로 쓰이는 이름이지만 Java 서블릿 환경의 기본값은 아니다. `SPRING_TOKEN`은 존재하지 않는 이름이다.
