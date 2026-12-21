---
id: bean-basic-003
keyword: bean-lifecycle
level: basic
type: choice
choices:
  - id: a
    text: "아무 소멸 메서드도 호출되지 않으며, 반드시 `destroyMethod`를 명시해야 한다"
  - id: b
    text: "`@Bean` 메서드가 반환한 타입의 `finalize()`가 호출된다"
  - id: c
    text: "`destroy`라는 이름의 메서드가 있으면 자동으로 호출된다"
  - id: d
    text: "public 무인자 `close` 또는 `shutdown` 메서드가 있으면 컨테이너가 추론해서 호출한다"
correct: d
---
# 문제
`DisposableBean`을 구현하지 않은 일반 싱글톤 빈을 `@Bean` 메서드로 등록하고 `destroyMethod`를 따로 지정하지 않았을 때, 컨테이너 종료 시 스프링의 기본 동작으로 올바른 것은?

# 해설
`@Bean`의 `destroyMethod` 기본값은 추론(inferred) 모드로, 빈에 public 무인자 `close` 또는 `shutdown` 메서드가 있으면 컨테이너 종료 시 그 메서드를 호출한다. 그래서 `DataSource`나 `ExecutorService`처럼 `close`/`shutdown`을 가진 객체는 별도 설정 없이 정리된다. 추론을 끄려면 `destroyMethod = ""`로 지정한다. 다만 빈이 `DisposableBean`을 구현하면 추론하지 않고, 프로토타입 빈은 컨테이너가 소멸 콜백을 호출하지 않는다.
`destroy`라는 이름이나 `finalize()`는 추론 대상이 아니다. `DisposableBean`을 구현하거나 `@PreDestroy`를 붙이면 그 콜백이 호출된다(`@PreDestroy`는 `jakarta.annotation.PreDestroy`).
