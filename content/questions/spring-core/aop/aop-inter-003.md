---
id: aop-inter-003
keyword: aop
level: intermediate
type: short
accepted:
  - spring.aop.proxy-target-class
  - proxy-target-class
  - proxytargetclass
  - spring.aop.proxytargetclass
  - spring.aop.proxy_target_class
  - proxy_target_class
---
# 문제
Spring Boot에서 AOP 프록시를 CGLIB(클래스 기반)로 만들지 JDK 동적 프록시로 만들지 정하는 설정 속성 이름은? (`spring.aop.`로 시작하는 이름을 쓰세요)

# 해설
`spring.aop.proxy-target-class`는 기본값이 `true`라서 Spring Boot(4.2, Spring Framework 7.1 기준)는 인터페이스가 있어도 CGLIB 프록시를 만든다. `false`로 바꾸면 인터페이스가 있는 빈에는 JDK 동적 프록시가 쓰인다.
`@EnableAspectJAutoProxy(proxyTargetClass = true)`의 속성과 같은 의미이며, 순수 Spring에서는 이 속성의 기본값이 `false`다.
