---
id: tx-adv-001
keyword: transaction
level: advanced
type: essay
rubric:
  - point: "ACID 네 가지 성질(원자성·일관성·격리성·지속성)을 각각 올바르게 설명한다"
    weight: 25
  - point: "격리 수준이 낮을수록 더티 리드·반복 불가능한 읽기·팬텀 리드가 허용되는 SQL 표준의 관계를 설명한다"
    weight: 30
  - point: "격리 수준과 성능(동시성)이 트레이드오프 관계임을 설명한다"
    weight: 15
  - point: "실제 DB는 표준과 다름을 PostgreSQL 사례(기본 READ COMMITTED, READ UNCOMMITTED는 READ COMMITTED처럼 동작, REPEATABLE READ에서 팬텀 리드 없음)로 든다"
    weight: 30
---
# 문제
트랜잭션의 ACID 성질을 설명하고, 격리 수준(isolation level)이 높아질수록 어떤 이상 현상이 막히는지 SQL 표준 기준으로 설명해 주세요. 또한 실제 데이터베이스(예: PostgreSQL)가 표준과 어떻게 다를 수 있는지 사례를 들어 설명해 주세요.

# 해설
ACID는 원자성(전부 반영되거나 전부 취소), 일관성(제약 조건을 만족하는 상태에서 다른 유효한 상태로 이동), 격리성(동시 트랜잭션이 서로 간섭하지 않는 정도), 지속성(커밋된 결과는 장애 후에도 유지)이다.
SQL 표준은 READ UNCOMMITTED, READ COMMITTED, REPEATABLE READ, SERIALIZABLE 네 수준을 정의하고, 수준별로 더티 리드·반복 불가능한 읽기·팬텀 리드의 허용 여부로 구분한다. READ UNCOMMITTED는 세 가지 모두, READ COMMITTED는 더티 리드만 막고, REPEATABLE READ는 팬텀 리드만 허용하며, SERIALIZABLE은 모두 막는다. 격리 수준이 높을수록 잠금·충돌·재시도 비용이 커져 동시성은 떨어지는 경향이 있다.
PostgreSQL 19 문서 기준으로 기본 격리 수준은 READ COMMITTED이고, READ UNCOMMITTED를 요청해도 READ COMMITTED처럼 동작해 더티 리드가 발생하지 않으며, REPEATABLE READ에서도 팬텀 리드가 발생하지 않는다(대신 직렬화 이상은 가능). 즉 표준이 "허용할 수 있다"고 한 것과 실제 구현이 허용하는 것은 다를 수 있으므로 사용하는 DB 문서를 확인해야 한다.

# 모범답안
ACID에서 원자성은 트랜잭션의 작업이 모두 반영되거나 모두 취소된다는 성질, 일관성은 트랜잭션 전후로 데이터가 제약 조건을 만족하는 유효한 상태를 유지한다는 성질, 격리성은 동시에 실행되는 트랜잭션이 서로의 중간 결과에 간섭받지 않는다는 성질, 지속성은 커밋된 결과가 장애가 나도 유지된다는 성질입니다.

SQL 표준은 격리 수준을 READ UNCOMMITTED, READ COMMITTED, REPEATABLE READ, SERIALIZABLE로 나누고 어떤 이상 현상을 허용하는지로 구분합니다. READ UNCOMMITTED는 더티 리드, 반복 불가능한 읽기, 팬텀 리드를 모두 허용하고, READ COMMITTED는 더티 리드를 막으며, REPEATABLE READ는 반복 불가능한 읽기까지 막고 팬텀 리드만 허용하고, SERIALIZABLE은 모두 막습니다. 수준이 높을수록 정합성은 좋아지지만 잠금이나 충돌, 재시도로 인해 동시성과 성능은 떨어지는 트레이드오프가 있습니다.

다만 실제 DB 구현은 표준과 다릅니다. PostgreSQL은 기본 격리 수준이 READ COMMITTED이고, READ UNCOMMITTED를 지정해도 READ COMMITTED처럼 동작해 더티 리드가 발생하지 않으며, REPEATABLE READ에서도 팬텀 리드가 발생하지 않습니다. 그래서 사용하는 DB의 문서로 실제 동작을 확인해야 합니다.
