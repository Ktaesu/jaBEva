---
id: tx-basic-002
keyword: transaction
level: basic
type: choice
choices:
  - id: a
    text: "다른 트랜잭션이 아직 커밋하지 않은 변경 내용을 읽는 현상"
  - id: b
    text: "같은 쿼리를 다시 실행했을 때 새로운 행이 조회되는 현상"
  - id: c
    text: "두 트랜잭션이 서로가 가진 잠금을 기다리며 영원히 멈추는 현상"
  - id: d
    text: "커밋한 데이터가 장애로 디스크에서 사라지는 현상"
correct: a
---
# 문제
SQL 표준에서 말하는 더티 리드(Dirty Read)는 무엇인가?

# 해설
더티 리드는 한 트랜잭션이 다른 트랜잭션이 아직 커밋하지 않은 변경을 읽는 현상이다. 그 트랜잭션이 나중에 롤백하면, 읽은 쪽은 존재한 적 없는 값을 근거로 동작한 셈이 된다.
b는 팬텀 리드, c는 데드락, d는 지속성(Durability) 위반에 해당한다. SQL 표준상 더티 리드는 READ UNCOMMITTED에서만 허용되며, READ COMMITTED 이상에서는 막힌다.
