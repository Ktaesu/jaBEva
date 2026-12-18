---
id: n-plus-one
category: jpa-db
name: N+1 문제
order: 2
---
N+1 문제는 목록을 가져오는 쿼리 1번 때문에, 각 결과의 연관 엔티티를 읽을 때마다 추가 쿼리가 N번 더 실행되는 현상이다. 예를 들어 회원 N명을 조회한 뒤 `member.getTeam().getName()`처럼 연관 객체에 접근하면 팀 조회 쿼리가 반복해서 나간다.

- 원인: 지연 로딩 프록시를 처음 사용할 때 SELECT가 나간다. JPQL은 SQL로 그대로 번역될 뿐 `fetch` 설정으로 연관을 자동 조인하지 않으므로, `EAGER`로 바꿔도 JPQL에서는 해결되지 않고 추가 쿼리가 나갈 수 있다.
- 해결: JPQL `join fetch`나 Spring Data JPA의 `@EntityGraph`로 필요한 연관을 한 번에 가져온다. 대안으로 `@BatchSize`나 `hibernate.default_batch_fetch_size`를 쓰면 `IN` 절로 묶어 조회한다.
- 컬렉션 주의: 컬렉션 fetch join은 부모 행이 중복될 수 있다(Hibernate 6 이상은 JPQL 결과의 루트 엔티티 중복을 자동 제거). 페이징과 함께 쓰면 Hibernate 6.x~7.3은 메모리에서 페이징하며 HHH90003004 경고를 남기고, 7.4부터는 대부분의 DB에서 SQL 서브쿼리로 처리한다.
- 확인: SQL 로그나 Hibernate 통계로 쿼리 횟수를 본다.
