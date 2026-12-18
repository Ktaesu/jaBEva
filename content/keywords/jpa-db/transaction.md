---
id: transaction
category: jpa-db
name: 트랜잭션
order: 3
---
트랜잭션은 여러 작업을 하나의 논리적 단위로 묶어 전부 성공(커밋)하거나 전부 취소(롤백)되게 하는 장치다. ACID는 원자성(Atomicity), 일관성(Consistency), 격리성(Isolation), 지속성(Durability)을 뜻한다.

- 격리 수준은 동시 실행 트랜잭션 사이의 간섭 정도를 정한다. SQL 표준은 READ UNCOMMITTED, READ COMMITTED, REPEATABLE READ, SERIALIZABLE을 정의하고, 수준이 낮을수록 더티 리드·반복 불가능한 읽기·팬텀 리드가 허용된다. 다만 실제 DB 구현은 표준과 다르다. PostgreSQL(문서 19 기준)은 기본이 READ COMMITTED이고, READ UNCOMMITTED를 요청해도 READ COMMITTED처럼 동작하며, REPEATABLE READ에서도 팬텀 리드가 발생하지 않는다.
- Spring의 `@Transactional`은 기본 프록시 모드에서 프록시를 거친 외부 호출만 가로챈다(AspectJ 모드는 자기 호출도 적용). 같은 클래스 안에서 다른 `@Transactional` 메서드를 부르는 자기 호출은 트랜잭션이 적용되지 않는다.
- 기본 롤백 대상은 RuntimeException과 Error이며, 체크 예외는 `rollbackFor`를 지정해야 롤백된다.
- 전파 기본값은 REQUIRED(기존 트랜잭션 참여)이고, REQUIRES_NEW는 기존 트랜잭션을 보류하고 새로 시작한다. `readOnly=true`는 최적화 힌트일 뿐 쓰기를 반드시 막지는 않는다. 격리 수준 기본값(Isolation.DEFAULT)은 DB 기본값을 따른다.
