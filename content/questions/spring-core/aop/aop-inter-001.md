---
id: aop-inter-001
keyword: aop
level: intermediate
type: short
accepted:
  - "@Aspect"
  - Aspect
  - "@aspect"
  - aspect
  - org.aspectj.lang.annotation.Aspect
  - "@org.aspectj.lang.annotation.Aspect"
  - 애스펙트
  - 어스펙트
  - 에스펙트
  - "@애스펙트"
  - "@어스펙트"
  - "@에스펙트"
---
# 문제
Spring AOP에서 Advice와 Pointcut을 담은 클래스를 하나의 횡단 관심사 모듈로 선언하기 위해 클래스에 붙이는 AspectJ 어노테이션 이름은? (`@` 포함 여부는 상관없습니다)

# 해설
`@Aspect`(`org.aspectj.lang.annotation.Aspect`)는 클래스가 Aspect임을 나타내며, 그 안에 `@Before`, `@Around` 같은 Advice 메서드와 `@Pointcut` 메서드를 선언한다. Spring AOP는 AspectJ의 어노테이션 스타일을 빌려 쓰지만 위빙은 AspectJ가 아닌 프록시로 처리한다.
`@Aspect`만으로는 스프링 빈으로 등록되지 않으므로 `@Component`를 붙이거나 `@Bean`으로 등록해야 한다.
