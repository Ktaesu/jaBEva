---
id: aop-basic-001
keyword: aop
level: basic
type: choice
choices:
  - id: a
    text: "컴파일 시점에 바이트코드를 직접 수정해 부가 기능 코드를 클래스에 삽입한다"
  - id: b
    text: "런타임에 대상 객체를 감싸는 프록시를 만들어 메서드 호출을 가로챈다"
  - id: c
    text: "JVM 시작 시 에이전트가 모든 클래스의 로딩 과정을 가로채 코드를 바꾼다"
  - id: d
    text: "애플리케이션 시작 시 대상 클래스의 소스 코드를 새로 생성해 다시 컴파일한다"
correct: b
---
# 문제
Spring AOP가 Aspect의 부가 기능을 대상 코드에 적용하는 기본 방식으로 올바른 것은?

# 해설
Spring AOP는 런타임에 스프링 빈을 감싸는 프록시 객체를 만들고, 프록시가 메서드 호출을 가로채 Advice를 적용하며 대상 객체에 호출을 위임하는 프록시 기반 위빙 방식이다. 순수 Spring에서는 인터페이스가 있으면 JDK 동적 프록시, 클래스 기반이면 CGLIB 프록시가 쓰이고, Spring Boot는 기본적으로 CGLIB를 쓴다.
컴파일 타임 위빙이나 로드 타임 위빙(JVM 에이전트)은 AspectJ가 지원하는 방식이며 Spring AOP의 기본 동작이 아니다.
