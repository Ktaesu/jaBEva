---
id: bean-adv-001
keyword: bean-lifecycle
level: advanced
type: essay
rubric:
  - point: "인스턴스 생성(생성자) → 의존성 주입 → Aware 콜백(BeanNameAware 등은 직접 호출되고 ApplicationContextAware 등은 postProcessBeforeInitialization 단계의 후처리기가 호출함) → BeanPostProcessor의 postProcessBeforeInitialization 순으로 초기화 전 단계를 올바르게 설명한다"
    weight: 25
  - point: "초기화 콜백 순서가 @PostConstruct → InitializingBean.afterPropertiesSet → 커스텀 init 메서드(@Bean initMethod)임을 설명하고, 이후 postProcessAfterInitialization에서 AOP 프록시 등으로 교체될 수 있음을 설명한다"
    weight: 35
  - point: "싱글톤 빈의 소멸 순서가 @PreDestroy → DisposableBean.destroy → 커스텀 destroy 메서드이며, 컨테이너 close() 또는 셧다운 훅(Spring Boot는 기본 등록)으로 실행된다고 설명한다"
    weight: 25
  - point: "@PostConstruct/@PreDestroy는 jakarta.annotation 패키지이며 CommonAnnotationBeanPostProcessor가 처리하고, @Bean destroyMethod는 close/shutdown을 추론하되 DisposableBean을 구현한 빈은 제외된다는 점을 언급한다"
    weight: 15
---
# 문제
스프링 빈의 생명주기를 생성부터 소멸까지 순서대로 설명하고, `@PostConstruct`, `afterPropertiesSet`, `initMethod`가 각각 어느 위치에 놓이는지 설명해 주세요.

# 해설
스프링은 빈 인스턴스를 만들고 의존성을 주입한 뒤 Aware 콜백을 호출하고(`ApplicationContextAware` 등 일부는 후처리기가 같은 단계에서 호출한다) `BeanPostProcessor.postProcessBeforeInitialization` 단계로 들어간다. 이 단계에서 `CommonAnnotationBeanPostProcessor`가 `@PostConstruct` 메서드를 먼저 호출하고, 이어서 `InitializingBean.afterPropertiesSet`, 커스텀 init 메서드 순으로 초기화 콜백이 실행되며, 그 뒤 `postProcessAfterInitialization`에서 AOP 프록시 등으로 교체될 수 있다.
컨테이너가 종료되면 싱글톤 빈에 대해 `@PreDestroy`, `DisposableBean.destroy`, 커스텀 destroy 메서드 순으로 소멸 콜백이 실행된다. 기준은 Spring Framework 7.1.0(Spring Boot 4.2.0)이며 `@PostConstruct`와 `@PreDestroy`는 `jakarta.annotation` 패키지로 `CommonAnnotationBeanPostProcessor`가 처리한다.

# 모범답안
스프링 컨테이너는 먼저 빈 인스턴스를 생성하고(생성자 호출), 의존성을 주입합니다. 이어서 `BeanNameAware` 같은 Aware 콜백을 호출합니다(`ApplicationContextAware` 등은 컨텍스트가 등록한 후처리기가 `postProcessBeforeInitialization` 단계에서 호출합니다). 그리고 등록된 `BeanPostProcessor`의 `postProcessBeforeInitialization` 단계로 들어갑니다.

이 단계에서 `CommonAnnotationBeanPostProcessor`가 `@PostConstruct`(`jakarta.annotation.PostConstruct`) 메서드를 먼저 호출하고, 이어서 `InitializingBean.afterPropertiesSet`, 마지막으로 `@Bean(initMethod)` 등으로 지정한 커스텀 init 메서드가 호출됩니다. 이후 `postProcessAfterInitialization`이 호출되는데, AOP나 `@Transactional`을 위한 프록시는 보통 이 단계에서 원본 빈을 감싸 대체합니다. 그러면 빈은 사용 가능한 상태가 됩니다.

컨테이너가 `close()`되거나 셧다운 훅이 실행되면(Spring Boot는 셧다운 훅을 기본 등록합니다) 싱글톤 빈의 소멸 콜백이 `@PreDestroy`, `DisposableBean.destroy`, 커스텀 destroy 메서드 순으로 실행됩니다(프로토타입 빈은 컨테이너가 소멸 콜백을 호출하지 않습니다). `@Bean`의 `destroyMethod`는 지정하지 않으면 public 무인자 `close`나 `shutdown` 메서드를 추론해 호출합니다(빈이 `DisposableBean`을 구현하면 추론하지 않습니다).
