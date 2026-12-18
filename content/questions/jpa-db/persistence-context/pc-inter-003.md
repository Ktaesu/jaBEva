---
id: pc-inter-003
keyword: persistence-context
level: intermediate
type: short
accepted:
  - AUTO
  - FlushModeType.AUTO
  - FlushModeType AUTO
  - FlushMode.AUTO
  - jakarta.persistence.FlushModeType.AUTO
  - FlushModeType.AUTO 모드
  - AUTO 모드
  - AUTO모드
  - 오토
  - AUTO(기본값)
  - AUTO(기본)
  - FlushModeType.AUTO(기본값)
---
# 문제
Jakarta Persistence 3.2의 `FlushModeType` 열거형 값은 `COMMIT`과 또 하나가 있다. 쿼리를 실행하기 전에 영속성 컨텍스트의 변경 내용이 쿼리 결과에 반영되도록 보장하는, 기본 flush 모드의 이름은?

# 해설
Jakarta Persistence 3.2의 `FlushModeType`에는 `AUTO`와 `COMMIT` 두 값이 있고 기본값은 `AUTO`다. `AUTO`에서는 쿼리 결과에 영향을 줄 수 있는 변경 내용이 그 쿼리에 보이도록 구현체가 보장해야 한다(명세 3.11.2. flush 외의 방법으로 보장해도 된다). Hibernate 7.4는 JPQL/HQL 쿼리가 쌓인 변경과 겹칠 때 쿼리 전에 flush하고, EntityManager로 실행하는 네이티브 SQL은 항상 flush한다.
`COMMIT`은 트랜잭션 커밋 시 flush하며, 구현체가 그 외 시점에 flush할 수는 있지만 요구되지는 않는다. 이 모드에서는 쿼리 결과에 변경 내용이 반영되는지가 명세상 보장되지 않는다.
