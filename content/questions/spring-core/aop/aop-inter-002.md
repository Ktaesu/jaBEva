---
id: aop-inter-002
keyword: aop
level: intermediate
type: short
accepted:
  - ProceedingJoinPoint
  - proceedingjoinpoint
  - org.aspectj.lang.ProceedingJoinPoint
---
# 문제
`@Around` Advice 메서드의 첫 번째 파라미터로 받으며, `proceed()` 메서드로 실제 대상 메서드를 실행할 수 있는 인터페이스의 이름은?

# 해설
`ProceedingJoinPoint`(`org.aspectj.lang.ProceedingJoinPoint`)는 `JoinPoint`를 확장해 `proceed()`를 제공하고, `@Around`에서만 쓸 수 있다. `proceed()`를 호출해야 대상 메서드(또는 다음 Advice)가 실행되며, 반환값을 그대로 돌려주지 않으면 호출자가 받는 값이 바뀐다.
`@Before`, `@After` 등 다른 Advice는 `proceed()`가 없는 `JoinPoint`를 받는다.
