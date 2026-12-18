---
id: npo-inter-003
keyword: n-plus-one
level: intermediate
type: short
accepted:
  - HHH90003004
  - HHH-90003004
---
# 문제
Hibernate 6.x~7.3에서 컬렉션 연관을 `join fetch`하면서 `setFirstResult`/`setMaxResults`(또는 Spring Data의 `Pageable`)로 페이징하면, Hibernate가 `firstResult/maxResults specified with collection fetch; applying in memory`라는 경고를 남긴다. 이 경고의 메시지 ID(`HHH`로 시작)는?

# 해설
`HHH90003004`는 Hibernate 6.x~7.3에서 컬렉션 fetch join에 페이징을 적용하면 DB에서 LIMIT/OFFSET으로 자르지 않고 조인 결과 전체를 읽어 메모리에서 페이징한다는 경고다(Hibernate 5의 HHH000104와 같은 메시지). 조인으로 부모 행이 자식 수만큼 늘어나 SQL의 행 수 제한이 부모 엔티티 수 제한과 맞지 않기 때문이며, 데이터가 많으면 메모리 부족과 성능 저하로 이어질 수 있다.
Hibernate 7.4(Spring Boot 4.2가 관리하는 7.4.15 포함)부터는 대부분의 DB에서 페이징이 SQL 서브쿼리로 처리되어 기본적으로 이 경고가 나오지 않고, `org.hibernate.limitInMemory` 힌트를 주거나 서브쿼리 offset을 지원하지 않는 DB에서만 나온다.
따라서 컬렉션은 fetch join 대신 `@BatchSize`/`hibernate.default_batch_fetch_size`로 가져오거나, 부모의 식별자만 먼저 페이징한 뒤 따로 조회하는 방식을 쓴다.
