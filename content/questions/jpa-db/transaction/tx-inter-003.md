---
id: tx-inter-003
keyword: transaction
level: intermediate
type: short
accepted:
  - 팬텀 리드
  - 팬텀 읽기
  - 유령 읽기
  - 유령 읽기 현상
  - 팬텀 리드 현상
  - phantom read
  - Phantom Reads
  - phantom
  - 팬텀
  - 팬텀 현상
  - 팬텀 리드(phantom read)
  - phantom read phenomenon
---
# 문제
한 트랜잭션이 같은 조건의 범위 쿼리를 두 번 실행했을 때, 그 사이에 다른 트랜잭션이 커밋한 새로운 행이 두 번째 결과에 나타나는 현상을 SQL 표준에서는 무엇이라 부르는가?

# 해설
팬텀 리드(Phantom Read)는 같은 조건의 쿼리를 반복할 때 다른 트랜잭션이 커밋한 삽입·삭제로 인해 결과 행 집합이 달라지는 현상이다. 이미 읽은 같은 행의 값이 바뀌는 반복 불가능한 읽기(non-repeatable read)와는 구분된다.
SQL 표준은 REPEATABLE READ까지 팬텀 리드를 허용하고 SERIALIZABLE에서 막는다. 다만 PostgreSQL 19 문서에 따르면 PostgreSQL의 REPEATABLE READ 구현은 팬텀 리드를 허용하지 않는다.
