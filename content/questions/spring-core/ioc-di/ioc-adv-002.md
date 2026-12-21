---
id: ioc-adv-002
keyword: ioc-di
level: advanced
type: essay
rubric:
  - point: "@Autowired가 먼저 타입으로 후보를 찾고, 같은 타입이 여러 개면 후보 선택 규칙이 필요하며 해결되지 않으면 NoUniqueBeanDefinitionException이 발생함을 설명한다"
    weight: 25
  - point: "@Qualifier로 후보를 좁히고 @Primary로 우선 후보를 지정하며, 그래도 구분되지 않으면 파라미터(필드) 이름과 빈 이름의 일치로 선택될 수 있음을 설명한다"
    weight: 25
  - point: "순환 참조가 생성자 주입에서는 해결되지 않아 BeanCurrentlyInCreationException 등으로 실패하고, Spring Boot 2.6부터 spring.main.allow-circular-references=false가 기본이라 금지됨을 설명한다"
    weight: 25
  - point: "순환 참조의 해결책으로 의존 방향을 재설계(공통 로직 분리, 이벤트 등)하거나 임시로 @Lazy 등을 쓸 수 있으며, 설계 개선이 근본 해결임을 설명한다"
    weight: 25
---
# 문제
스프링 컨테이너가 같은 타입의 빈 후보가 여러 개일 때 주입 대상을 어떻게 결정하는지 설명하고, 빈 사이의 순환 참조가 생겼을 때의 동작과 해결 방법을 설명해 주세요.

# 해설
`@Autowired`는 먼저 타입으로 후보를 찾고, 후보가 여러 개이면 먼저 `@Qualifier`로 후보를 좁히고, 남은 후보 중 `@Primary` 빈을 우선 선택하며, 그래도 정해지지 않으면 파라미터·필드 이름과 같은 빈 이름을 고른다(파라미터 이름은 `-parameters` 컴파일 옵션이 필요하다). `@Priority` 같은 다른 기준으로도 정해지지 않으면 `NoUniqueBeanDefinitionException`이 발생한다.
순환 참조는 생성자 주입에서는 컨테이너가 해결하지 못해 `BeanCurrentlyInCreationException`으로 실패한다. Spring Boot 2.6부터는 `spring.main.allow-circular-references`의 기본값이 `false`여서 세터·필드 주입 간 순환도 기본적으로 금지된다(Spring Boot 4.2.0, Spring Framework 7.1.0 기준으로도 같은 기본 동작이다).
임시로는 속성으로 허용하거나 주입 지점에 `@Lazy`를 붙여 지연 해소 프록시를 주입할 수 있지만 임시방편이고, 공통 로직을 별도 빈으로 분리하는 등 의존 방향을 바꾸는 것이 근본 해결이다.

# 모범답안
스프링은 `@Autowired`할 때 먼저 타입으로 후보 빈을 찾습니다. 같은 타입이 여러 개이면 주입 지점의 `@Qualifier`로 후보를 먼저 좁히고, 남은 후보 중 `@Primary` 빈이 있으면 그것을 우선 선택하며, 그래도 정해지지 않으면 파라미터나 필드 이름과 같은 빈 이름의 후보를 고릅니다. `@Priority` 같은 다른 기준까지 적용해도 하나로 정해지지 않으면 `NoUniqueBeanDefinitionException`이 발생합니다.

순환 참조는 A가 B를, B가 A를 의존하는 상황입니다. 생성자 주입에서는 둘 중 어느 쪽도 먼저 만들 수 없어 컨테이너가 해결하지 못하고 `BeanCurrentlyInCreationException`으로 실패합니다. Spring Boot 2.6부터는 `spring.main.allow-circular-references=false`가 기본이라 세터나 필드 주입 사이의 순환도 기본적으로 금지되고 애플리케이션 시작이 실패합니다(Spring Boot 4.2.0 기준).

해결책은 먼저 공통 로직을 별도 빈으로 분리하거나 이벤트로 느슨하게 연결하는 등 의존 방향을 재설계하는 것이 근본적입니다. 임시로는 주입 지점에 `@Lazy`를 붙여 지연 해소 프록시를 주입하거나 위 속성을 `true`로 허용할 수 있지만, 설계 문제를 감추는 것이므로 권장되지 않습니다.
