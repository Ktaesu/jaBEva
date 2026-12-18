---
id: tx-basic-003
keyword: transaction
level: basic
type: choice
choices:
  - id: a
    text: "모든 예외에서 롤백된다."
  - id: b
    text: "체크 예외와 언체크 예외 모두 롤백되지 않고 개발자가 직접 롤백해야 한다."
  - id: c
    text: "체크 예외에서만 롤백되고 RuntimeException에서는 커밋된다."
  - id: d
    text: "RuntimeException과 Error에서는 롤백되지만, 체크 예외에서는 롤백되지 않고 커밋된다."
correct: d
---
# 문제
Spring `@Transactional` 메서드에서 별도 설정 없이 예외가 메서드 밖으로 던져졌을 때의 기본 롤백 규칙으로 옳은 것은?

# 해설
Spring Framework 참조 문서(7.x 기준)와 `@Transactional` Javadoc에 따르면 기본값은 `RuntimeException`과 `Error`에서 롤백하고, 체크 예외(`Exception`의 비런타임 하위 타입)에서는 롤백하지 않는 것이다. 체크 예외를 던지면 트랜잭션은 롤백되지 않고 커밋된다.
체크 예외에서도 롤백하려면 `@Transactional(rollbackFor = Exception.class)`처럼 지정한다. Spring 6.2부터는 `@EnableTransactionManagement(rollbackOn=ALL_EXCEPTIONS)`로 기본 규칙을 전역에서 바꿀 수도 있다.
