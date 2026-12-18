---
id: bean-basic-004
keyword: bean-lifecycle
level: basic
type: choice
choices:
  - id: a
    text: "빈 정의(BeanDefinition)를 XML에서 읽어 올 때만 호출되는 인터페이스다"
  - id: b
    text: "빈의 초기화 전후에 개입해 빈을 가공하거나 프록시로 교체할 수 있으며, AOP 프록시는 보통 초기화 이후 단계에서 만들어진다"
  - id: c
    text: "빈이 소멸될 때만 호출되어 자원 해제를 대신 수행한다"
  - id: d
    text: "일반적인 `BeanPostProcessor`는 빈 생성자가 호출되기 전에 인스턴스를 대신 만들어 주는 팩토리다"
correct: b
---
# 문제
`BeanPostProcessor`의 역할로 올바른 것은?

# 해설
`BeanPostProcessor`는 컨테이너가 만든 빈 인스턴스에 대해 초기화 콜백 전(`postProcessBeforeInitialization`)과 후(`postProcessAfterInitialization`)에 호출되어, 빈을 수정하거나 다른 객체(프록시 등)로 바꿔 반환할 수 있다. `@Transactional`이나 AOP가 적용된 빈은 보통 초기화 이후 단계에서 프록시로 감싸져 컨테이너에 등록된다.
`@PostConstruct` 처리(`CommonAnnotationBeanPostProcessor`)도 이 인터페이스의 구현이다. 빈 정의를 다루는 것은 `BeanFactoryPostProcessor`이며, 소멸 시점만 담당하는 인터페이스도 아니고, 기본적으로 인스턴스가 만들어진 이후에 동작한다(하위 인터페이스인 `InstantiationAwareBeanPostProcessor`는 예외적으로 생성 단계에 개입할 수 있다).
