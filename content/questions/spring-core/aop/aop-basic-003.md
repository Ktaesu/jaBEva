---
id: aop-basic-003
keyword: aop
level: basic
type: choice
choices:
  - id: a
    text: "`this`로 호출하면 프록시를 거치지 않고 대상 객체의 메서드를 직접 호출하기 때문이다"
  - id: b
    text: "같은 클래스 안의 메서드는 스프링이 빈으로 인식하지 못해 프록시 생성이 실패하기 때문이다"
  - id: c
    text: "내부 호출은 항상 새 스레드에서 실행되어 Advice가 다른 스레드에 묶이기 때문이다"
  - id: d
    text: "Pointcut 표현식이 같은 클래스 안에서의 호출은 매칭하지 못하도록 막혀 있기 때문이다"
correct: a
---
# 문제
같은 클래스의 `public` 메서드 A가 같은 클래스의 `@Transactional` 메서드 B를 `this`로(생략 포함) 호출하면 B의 트랜잭션 Advice가 적용되지 않는다. 그 이유는?

# 해설
Spring AOP의 Advice는 프록시가 호출을 가로채야 동작한다. 외부에서 빈을 호출하면 프록시를 통하지만, 대상 객체 내부에서 `this.B()`로 호출하면 프록시를 거치지 않고 대상 객체의 메서드가 바로 실행되어 Advice가 빠진다(자기 호출 문제).
해결은 B를 다른 빈으로 분리해 주입받아 호출하거나, 자기 자신의 프록시를 주입받는 방법 등이 있고, 프록시가 아닌 AspectJ 위빙을 쓰면 이 제약이 없다.
