---
id: ioc-di
category: spring-core
name: IoC·DI
order: 1
---
IoC(제어의 역전)는 객체 생성과 의존 관계 연결의 제어권을 개발자 코드가 아닌 컨테이너에 넘기는 설계 원칙이고, DI(의존성 주입)는 필요한 의존 객체를 외부에서 넣어 주는 방식으로 이를 구현하는 대표적인 방법이다.

- 컨테이너: `BeanFactory`를 확장한 `ApplicationContext`가 이벤트 발행, 메시지 소스, 환경 추상화 같은 기능을 더해 일반적으로 쓰인다.
- 주입 방식: 생성자, 세터, 필드 주입이 있다. 생성자 주입은 필수 의존성을 `final`로 불변하게 두고 테스트하기 쉬워 권장되며, 생성자가 하나뿐이면 `@Autowired`를 생략할 수 있다(Spring 4.3부터).
- 후보 선택: 타입으로 찾고, 같은 타입이 여러 개면 `@Qualifier`로 후보를 좁힌 뒤 `@Primary` 빈을 우선하며, 그래도 정해지지 않으면 주입 지점 이름과 같은 빈 이름을 고른다. `@Priority` 같은 다른 기준으로도 정해지지 않으면 `NoUniqueBeanDefinitionException`이다.
- 빈 등록: `@Component` 계열은 컴포넌트 스캔으로, `@Configuration`의 `@Bean` 메서드는 직접 등록한다.
- 순환 참조: Spring Boot 2.6부터 `spring.main.allow-circular-references=false`가 기본이라 금지된다(Framework 자체 기본은 허용). 일반적인 생성자 주입 간 순환은 속성과 무관하게 실패한다(`@Lazy`로 우회 가능).
- 스코프: 기본은 싱글톤이며, 프로토타입 빈을 싱글톤에 직접 주입하면 주입 시점에 한 번만 생성된다.
