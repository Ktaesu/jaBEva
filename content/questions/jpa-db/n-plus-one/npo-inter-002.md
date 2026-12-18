---
id: npo-inter-002
keyword: n-plus-one
level: intermediate
type: short
accepted:
  - "@EntityGraph"
  - EntityGraph
  - 엔티티그래프
  - "@엔티티그래프"
  - entity graph
  - "@entity graph"
---
# 문제
Spring Data JPA에서 JPQL을 직접 쓰지 않고도, 리포지토리 메서드에 `attributePaths = {"team"}`처럼 지정해 연관 엔티티를 함께 로딩하도록 하는 애노테이션 이름은?

# 해설
`@EntityGraph`는 리포지토리 쿼리 메서드(파생 쿼리 포함)에 붙여, 함께 가져올 연관을 `attributePaths`로 선언한다. 해당 연관이 쿼리 실행 시 즉시 로딩되므로, `join fetch`를 직접 쓰지 않고도 N+1을 피할 수 있다. 미리 정의한 이름 붙은 엔티티 그래프(`@NamedEntityGraph`)를 `value`로 참조할 수도 있다.
`@BatchSize`는 `IN` 절로 묶어 조회하는 다른 방식이며, 연관을 한 쿼리에 조인하는 도구는 아니다.
