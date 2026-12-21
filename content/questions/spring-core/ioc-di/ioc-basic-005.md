---
id: ioc-basic-005
keyword: ioc-di
level: basic
type: choice
choices:
  - id: a
    text: "후보가 여러 개면 항상 `NoUniqueBeanDefinitionException`이 발생하고 `@Primary`는 영향을 주지 못한다"
  - id: b
    text: "먼저 등록된 빈이 무조건 선택되므로 `@Primary`는 등록 순서를 바꾸는 용도다"
  - id: c
    text: "같은 타입의 후보가 여러 개일 때 `@Primary`가 붙은 빈이 우선 주입된다"
  - id: d
    text: "`@Primary`가 붙은 빈은 다른 빈에는 주입되지 않고 컨테이너 내부에서만 쓰인다"
correct: c
---
# 문제
같은 인터페이스를 구현한 빈이 두 개 이상 등록되어 있을 때, 하나의 빈을 주입받는 지점에서 `@Primary`의 역할은?

# 해설
스프링은 `@Autowired`할 때 먼저 타입으로 후보를 찾는데, 후보가 여러 개면 `@Primary`가 붙은 빈을 우선 주입한다. 특정 주입 지점에서 다른 빈을 쓰고 싶으면 `@Qualifier`로 이름이나 한정자를 지정해 좁힐 수 있다.
`@Primary`·`@Qualifier` 같은 선택 기준도 없고 주입 지점 이름과 같은 빈 이름도 없어 후보를 하나로 정하지 못하면 `NoUniqueBeanDefinitionException`이 발생한다. 등록 순서로 결정하지 않으며, `@Primary`는 주입 대상을 선택할 때 쓰이는 표시일 뿐이다. 다만 `List<인터페이스>`처럼 컬렉션으로 주입받으면 `@Primary`와 무관하게 타입이 일치하는 빈이 모두 들어온다.
