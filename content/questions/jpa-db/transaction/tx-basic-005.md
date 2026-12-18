---
id: tx-basic-005
keyword: transaction
level: basic
type: choice
choices:
  - id: a
    text: "쓰기 쿼리를 실행하면 Spring이 항상 예외를 던져 막아 준다."
  - id: b
    text: "해당 트랜잭션의 격리 수준이 자동으로 SERIALIZABLE로 올라간다."
  - id: c
    text: "읽기 전용 트랜잭션이라는 최적화 힌트로, 쓰기 시도를 반드시 실패시키지는 않는다."
  - id: d
    text: "트랜잭션이 시작되지 않고 DB 커넥션 없이 실행된다."
correct: c
---
# 문제
`@Transactional(readOnly = true)`에 대한 설명으로 가장 알맞은 것은?

# 해설
`@Transactional` Javadoc은 `readOnly`를 "실질적으로 읽기 전용인 트랜잭션"임을 알려 런타임 최적화를 허용하는 플래그로 정의하며, 이는 실제 트랜잭션 서브시스템에 대한 힌트일 뿐 쓰기 시도를 반드시 실패시키지는 않는다고 명시한다. 힌트를 해석하지 못하는 트랜잭션 매니저는 예외 없이 조용히 무시한다.
읽기 전용이어도 트랜잭션은 시작되며, 격리 수준은 `isolation` 속성으로 따로 정한다. 쓰기를 막는 정도는 JDBC 드라이버·DB 구현에 따라 다르다.
