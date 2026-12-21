---
id: aop-basic-002
keyword: aop
level: basic
type: choice
choices:
  - id: a
    text: "`@Before`"
  - id: b
    text: "`@AfterReturning`"
  - id: c
    text: "`@After`"
  - id: d
    text: "`@Around`"
correct: d
---
# 문제
대상 메서드를 호출할지 말지, 인자와 반환값을 바꿀지를 Advice 안에서 직접 제어할 수 있는 Advice 종류는?

# 해설
`@Around`는 `ProceedingJoinPoint`를 받아 `proceed()`를 호출해야 대상 메서드가 실행되므로, 호출 전후 로직·인자 변경·반환값 변경·예외 처리·호출 생략까지 모두 제어할 수 있다. `proceed()`를 호출하지 않으면 대상 메서드는 실행되지 않는다.
`@Before`는 대상 호출 전에 실행될 뿐 예외를 던지는 것 외에는 호출을 막을 수 없고, `@AfterReturning`은 정상 반환 뒤, `@After`는 정상·예외와 관계없이 종료 뒤(finally와 유사)에 실행된다.
