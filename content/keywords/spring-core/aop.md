---
id: aop
category: spring-core
name: AOP
order: 2
---
AOP(관점 지향 프로그래밍)는 로깅·트랜잭션·보안처럼 여러 클래스에 흩어지는 횡단 관심사를 핵심 로직에서 분리하는 방식이다. 핵심 용어는 횡단 관심사를 모은 Aspect, 부가 기능인 Advice, 적용 대상을 고르는 Pointcut, 끼어들 수 있는 지점인 JoinPoint, 이를 대상에 엮는 Weaving이다.

- 동작: Spring AOP는 런타임에 프록시를 만들어 호출을 가로챈다. 인터페이스가 있으면 JDK 동적 프록시, 클래스 기반이면 CGLIB를 쓴다. Spring Boot(4.2, Framework 7.1 기준)는 `spring.aop.proxy-target-class=true`가 기본이라 CGLIB를 쓴다.
- Advice: `@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`, `@Around`. `@Around`는 `proceed()`로 대상 호출 여부를 제어한다.
- 한계: 스프링 빈의 메서드 실행 지점만 대상이다. 같은 클래스 안의 `this.method()` 호출(자기 호출)은 프록시를 거치지 않아 적용되지 않는다. `@Transactional`이 대표적인 프록시 기반 AOP다.
- 순서와 대안: Aspect 순서는 `@Order`로 정하고, 필드·생성자 같은 지점이 필요하면 AspectJ 위빙을 쓴다.
