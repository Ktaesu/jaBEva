---
id: tx-inter-002
keyword: transaction
level: intermediate
type: short
accepted:
  - rollbackFor
  - rollbackFor 속성
  - "@Transactional(rollbackFor)"
  - rollbackFor=Exception.class
  - "@Transactional(rollbackFor=Exception.class)"
---
# 문제
Spring의 `@Transactional`(`org.springframework.transaction.annotation.Transactional`)은 기본적으로 체크 예외에서 롤백하지 않는다. 롤백할 예외를 클래스(Class) 타입으로 지정할 때 사용하는 속성 이름은?

# 해설
`rollbackFor`는 롤백을 일으켜야 하는 예외 타입(`Throwable`의 하위 클래스)을 지정하는 속성이며, 해당 타입과 그 하위 타입을 타입 안전하게 매칭한다. 예: `@Transactional(rollbackFor = Exception.class)`.
기본 규칙은 `RuntimeException`과 `Error`만 롤백이다. 반대로 특정 런타임 예외에서 롤백하지 않으려면 `noRollbackFor`를 쓴다.
