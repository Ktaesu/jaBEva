---
id: ioc-basic-002
keyword: ioc-di
level: basic
type: choice
choices:
  - id: a
    text: "`ApplicationContext`는 `BeanFactory`를 확장해 이벤트 발행, 메시지 소스, 환경 추상화 같은 기능을 더한 컨테이너다"
  - id: b
    text: "`BeanFactory`는 `ApplicationContext`를 확장한 인터페이스로 더 많은 부가 기능을 제공한다"
  - id: c
    text: "`ApplicationContext`는 빈을 생성하지 못하고 `BeanFactory`가 만든 빈을 조회만 한다"
  - id: d
    text: "`BeanFactory`는 의존성 주입을 지원하지 않고 `ApplicationContext`만 지원한다"
correct: a
---
# 문제
스프링의 `BeanFactory`와 `ApplicationContext`의 관계로 올바른 것은?

# 해설
`BeanFactory`는 빈의 생성, 의존성 주입, 조회를 담당하는 기본 컨테이너 인터페이스이고, `ApplicationContext`는 이를 확장해 이벤트 발행, 메시지 소스(국제화), 환경 추상화 등의 기능을 더한 것이다. 일반적인 애플리케이션에서는 `ApplicationContext`를 사용한다.
상속 방향이 반대로 서술되었거나, `BeanFactory`가 DI를 지원하지 않는다는 설명은 틀리다. 두 컨테이너 모두 빈 생성과 DI를 수행한다.
