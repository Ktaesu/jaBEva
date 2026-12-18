---
id: aop-basic-004
keyword: aop
level: basic
type: choice
choices:
  - id: a
    text: "스프링 빈의 `public` 메서드 실행 전후에 로깅 Advice를 적용하는 것"
  - id: b
    text: "`@annotation` 포인트컷으로 특정 어노테이션이 붙은 메서드만 골라 Advice를 적용하는 것"
  - id: c
    text: "객체의 필드 값을 읽거나 쓰는 시점, `new`로 객체를 생성하는 시점에 Advice를 적용하는 것"
  - id: d
    text: "예외가 던져졌을 때 `@AfterThrowing`으로 예외 정보를 기록하는 것"
correct: c
---
# 문제
Spring AOP(프록시 기반)만으로는 할 수 없는 것은?

# 해설
Spring AOP는 프록시로 메서드 호출을 가로채므로 지원하는 조인 포인트는 스프링 빈의 메서드 실행뿐이다. 필드 접근이나 `new`로 하는 객체 생성, 생성자 실행 같은 조인 포인트는 프록시로 가로챌 수 없으며, 이런 지점이 필요하면 컴파일 타임·로드 타임 위빙을 지원하는 AspectJ를 써야 한다.
빈의 메서드 실행에 대한 로깅, `@annotation` 포인트컷, `@AfterThrowing`은 모두 Spring AOP로 가능하다.
