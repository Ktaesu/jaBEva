---
id: bean-inter-002
keyword: bean-lifecycle
level: intermediate
type: short
accepted:
  - afterPropertiesSet
  - afterPropertiesSet()
  - InitializingBean.afterPropertiesSet
  - InitializingBean.afterPropertiesSet()
  - 애프터프로퍼티즈셋
---
# 문제
`InitializingBean` 인터페이스가 선언한 단 하나의 메서드로, 모든 빈 프로퍼티가 설정된 뒤 호출되는 메서드의 이름은? (메서드 이름만 쓰세요)

# 해설
`InitializingBean`의 `afterPropertiesSet()`은 의존성 주입을 포함한 프로퍼티 설정이 끝난 뒤 컨테이너가 호출하는 초기화 콜백이다. `@PostConstruct` 다음, `@Bean(initMethod)`로 지정한 메서드 이전에 실행된다.
스프링 코드에 결합되는 인터페이스이므로 일반 애플리케이션 빈에서는 `@PostConstruct`나 `initMethod`가 더 흔히 권장된다.
