---
id: npo-inter-001
keyword: n-plus-one
level: intermediate
type: short
accepted:
  - hibernate.default_batch_fetch_size
  - spring.jpa.properties.hibernate.default_batch_fetch_size
  - default_batch_fetch_size
---
# 문제
지연 로딩되는 연관 엔티티나 컬렉션을 여러 건 한꺼번에 `IN` 절로 묶어 조회하도록, 애플리케이션 전체에 배치 페치 크기를 지정하는 Hibernate 설정 속성 이름은? (`hibernate.`로 시작하는 이름을 쓰세요)

# 해설
`hibernate.default_batch_fetch_size`는 지연 로딩 대상(프록시나 컬렉션)을 초기화할 때, 같은 종류의 미초기화 대상을 지정한 개수까지 모아 `IN` 절 한 번으로 조회하게 한다(방언에 따라 배열 파라미터를 쓰기도 한다). 예를 들어 값이 100이면 N+1의 N번 쿼리가 대략 N/100번으로 줄어든다. Spring Boot에서는 `spring.jpa.properties.hibernate.default_batch_fetch_size`로 전달한다. `spring.jpa.properties.*` 아래 이름은 Hibernate 이름과 정확히 같아야 하며 Spring Boot는 완화된 바인딩(relaxed binding)을 적용하지 않는다.
특정 엔티티나 컬렉션에만 적용하려면 `@BatchSize`를 쓴다. 쿼리 횟수를 0으로 만드는 방법은 아니지만, 컬렉션 fetch join의 페이징 문제 없이 N+1을 크게 줄일 수 있다.
