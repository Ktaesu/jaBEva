---
id: bean-lifecycle
category: spring-core
name: Bean 생명주기
order: 3
---
Bean 생명주기는 컨테이너가 빈을 생성하고 의존성을 주입하고 초기화한 뒤, 종료 시 소멸시키는 과정이다. 기준은 Spring Boot 4.2.0(Spring Framework 7.1.0), JDK 25이며 애너테이션은 `jakarta.annotation` 패키지다.

- 초기화: 생성자 → 의존성 주입 → Aware 콜백(`BeanNameAware` 등은 직접, `ApplicationContextAware` 등은 후처리기가 호출) → `postProcessBeforeInitialization`(이 단계에서 `CommonAnnotationBeanPostProcessor`가 `@PostConstruct` 실행) → `afterPropertiesSet` → init 메서드 → `postProcessAfterInitialization`.
- 소멸: `@PreDestroy` → `DisposableBean.destroy` → destroy 메서드. `@PostConstruct`와 `@PreDestroy`는 `CommonAnnotationBeanPostProcessor`가 처리한다.
- `BeanPostProcessor`는 초기화 전후에 개입하며, AOP 프록시는 보통 초기화 이후 단계에서 만들어진다.
- `@Bean`의 `destroyMethod`를 생략하면 public 무인자 `close`나 `shutdown`을 추론해 호출한다(`DisposableBean` 구현 빈은 제외).
- 싱글톤은 시작 시 미리 생성되고(`@Lazy`로 지연 가능), 프로토타입은 소멸 콜백이 호출되지 않는다.
- 종료는 `close()`나 셧다운 훅으로 실행되며 Spring Boot가 훅을 등록한다.
