---
id: bean-basic-001
keyword: bean-lifecycle
level: basic
type: choice
choices:
  - id: a
    text: "`afterPropertiesSet` → `@PostConstruct` → `@Bean(initMethod)`로 지정한 메서드"
  - id: b
    text: "`@Bean(initMethod)`로 지정한 메서드 → `@PostConstruct` → `afterPropertiesSet`"
  - id: c
    text: "`@PostConstruct` → `afterPropertiesSet` → `@Bean(initMethod)`로 지정한 메서드"
  - id: d
    text: "`@PostConstruct` → `@Bean(initMethod)`로 지정한 메서드 → `afterPropertiesSet`"
correct: c
---
# 문제
하나의 빈에 서로 다른 메서드로 구현된 세 가지 초기화 콜백(`@PostConstruct`, `InitializingBean.afterPropertiesSet`, `@Bean(initMethod)`로 지정한 메서드)이 모두 있을 때, 스프링이 호출하는 순서로 올바른 것은?

# 해설
스프링은 의존성 주입이 끝난 뒤 `BeanPostProcessor.postProcessBeforeInitialization` 단계에서 `@PostConstruct`를 먼저 호출하고, 이어서 `InitializingBean.afterPropertiesSet`, 마지막으로 `initMethod`로 지정한 커스텀 init 메서드를 호출한다. 이 순서는 Spring Framework 7.1.0(Spring Boot 4.2.0)에서도 같다.
`@PostConstruct`는 `jakarta.annotation.PostConstruct`이며 `CommonAnnotationBeanPostProcessor`가 처리하기 때문에 `afterPropertiesSet`보다 앞선다. 나머지 선택지는 이 순서를 뒤섞은 것이다. 같은 메서드가 `@PostConstruct`와 `initMethod`로 동시에 지정되면 한 번만 호출된다.
