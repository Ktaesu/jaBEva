---
id: pc-basic-005
keyword: persistence-context
level: basic
type: choice
choices:
  - id: a
    text: "기본값은 false이며, 직접 켜 주기 전에는 컨트롤러에서 항상 준영속 엔티티만 다루게 된다"
  - id: b
    text: "기본값은 true이며, 요청 처리 내내 EntityManager가 열려 있고 시작 시 경고 로그가 남는다"
  - id: c
    text: "기본값은 true이지만 서비스 계층의 트랜잭션이 끝나면 곧바로 영속성 컨텍스트가 닫힌다"
  - id: d
    text: "기본값이 따로 없어서 JPA를 쓰려면 반드시 설정 파일에 값을 직접 지정해야 한다"
correct: b
---
# 문제
Spring Boot의 JPA 웹 애플리케이션에서 `spring.jpa.open-in-view`를 명시하지 않은 기본 상태에 대한 설명으로 알맞은 것은?

# 해설
Spring Boot에서 `spring.jpa.open-in-view`의 기본값은 `true`다. 서블릿 웹 애플리케이션이면 Boot가 `OpenEntityManagerInViewInterceptor`를 기본으로 등록한다(Spring Boot 4.2 참조 문서 "SQL Databases"의 Open EntityManager in View, 3.5·4.0 문서도 같은 설명). 이 경우 요청이 들어올 때부터 응답이 끝날 때까지 EntityManager가 요청 스레드에 바인딩되어, 서비스 트랜잭션이 끝난 뒤에도 컨트롤러와 뷰에서 지연 로딩이 가능하다.
이 값을 명시하지 않으면 Boot는 시작 시 "spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning" 경고를 남긴다(Spring Boot 4.2.0 소스의 `JpaBaseConfiguration`. 이 경고는 참조 문서에는 없고 문구는 버전에 따라 바뀔 수 있다). 값을 명시하면 경고가 사라진다.
