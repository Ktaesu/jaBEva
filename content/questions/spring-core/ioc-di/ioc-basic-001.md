---
id: ioc-basic-001
keyword: ioc-di
level: basic
type: choice
choices:
  - id: a
    text: "개발자가 `new`로 객체를 직접 생성해 의존 관계를 코드에 고정하는 설계 방식"
  - id: b
    text: "모든 객체를 싱글톤으로 만들어 전역 변수처럼 공유하는 설계 방식"
  - id: c
    text: "객체의 생성과 의존 관계 연결을 코드가 아닌 컨테이너가 맡도록 제어권을 넘기는 설계 원칙"
  - id: d
    text: "객체를 직렬화해 외부 저장소에 보관했다가 필요할 때 복원하는 설계 방식"
correct: c
---
# 문제
IoC(Inversion of Control)와 DI(Dependency Injection)에 대한 설명으로 올바른 것은?

# 해설
IoC는 객체 생성과 의존 관계 연결의 제어권을 개발자 코드에서 컨테이너로 넘기는 설계 원칙이고, DI는 필요한 의존 객체를 외부에서 넣어 주는 방식으로 IoC를 구현하는 대표적인 방법이다. 스프링에서는 `ApplicationContext`가 이 역할을 한다.
`new`로 직접 생성하는 것은 IoC와 반대 방향이며, 싱글톤 공유나 직렬화는 IoC·DI의 정의와 관련이 없다.
