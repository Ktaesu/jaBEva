---
id: bean-inter-001
keyword: bean-lifecycle
level: intermediate
type: short
accepted:
  - "@PostConstruct"
  - PostConstruct
  - "@jakarta.annotation.PostConstruct"
  - jakarta.annotation.PostConstruct
  - 포스트컨스트럭트
  - "@포스트컨스트럭트"
---
# 문제
의존성 주입이 끝난 직후 한 번 실행되도록 빈의 초기화 메서드에 붙이는, `jakarta.annotation` 패키지의 애너테이션 이름은?

# 해설
`@PostConstruct`(`jakarta.annotation.PostConstruct`)를 붙인 메서드는 의존성 주입이 끝난 뒤 빈이 사용되기 전에 호출된다. 스프링에서는 `CommonAnnotationBeanPostProcessor`가 이를 처리하며, 호출 순서는 `@PostConstruct` → `afterPropertiesSet` → 커스텀 init 메서드다.
Spring Framework 7.1.0(Spring Boot 4.2.0)은 `jakarta.*` 네임스페이스를 사용하므로 예전 `javax.annotation.PostConstruct`가 아니다. 소멸 시점의 짝은 `@PreDestroy`다.
