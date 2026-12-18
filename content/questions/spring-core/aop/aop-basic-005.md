---
id: aop-basic-005
keyword: aop
level: basic
type: choice
choices:
  - id: a
    text: "인터페이스 유무와 관계없이 항상 JDK 동적 프록시를 사용한다"
  - id: b
    text: "기본값 `spring.aop.proxy-target-class=true`에 따라 인터페이스가 있어도 CGLIB 클래스 기반 프록시를 사용한다"
  - id: c
    text: "인터페이스가 있으면 JDK 동적 프록시, 없으면 CGLIB를 쓰며 Boot가 이를 바꾸지 않는다"
  - id: d
    text: "프록시를 만들지 않고 시작 시 AspectJ 컴파일러로 바이트코드를 직접 수정한다"
correct: b
---
# 문제
Spring Boot 4.2(Spring Framework 7.1)에서 AOP 자동 설정을 사용할 때 별도 설정 없이 쓰이는 프록시 방식은?

# 해설
Spring Boot는 `spring.aop.proxy-target-class` 속성의 기본값이 `true`이므로 대상 빈이 인터페이스를 구현해도 CGLIB로 클래스 기반 프록시(대상 클래스의 서브클래스)를 만든다. 이 기본값은 Spring Boot 4.2에서도 유지된다. `false`로 바꾸면 인터페이스가 있는 빈에 JDK 동적 프록시를 쓸 수 있다.
순수 Spring Framework에서 `@EnableAspectJAutoProxy`의 `proxyTargetClass` 기본값은 `false`라는 점과 구분해야 한다.
