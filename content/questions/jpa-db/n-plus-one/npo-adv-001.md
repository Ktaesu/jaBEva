---
id: npo-adv-001
keyword: n-plus-one
level: advanced
type: essay
rubric:
  - point: "N+1이 목록 쿼리 1번과 연관 접근 시 지연 로딩 쿼리 N번으로 발생하며, JPQL은 fetch 설정대로 조인하지 않아 EAGER로 바꿔도 해결되지 않음을 설명한다"
    weight: 30
  - point: "ToOne 연관은 JPQL join fetch 또는 @EntityGraph로 한 쿼리에 함께 가져와 해결한다고 설명한다"
    weight: 25
  - point: "컬렉션 fetch join의 문제(부모 행 중복, 페이징 시 Hibernate 6.x~7.3에서의 메모리 페이징 경고와 부하 또는 7.4+의 SQL 서브쿼리 처리, 여러 List 동시 fetch 불가)를 설명한다"
    weight: 25
  - point: "@BatchSize 또는 hibernate.default_batch_fetch_size로 IN 절 묶음 조회하는 대안을 설명한다"
    weight: 20
---
# 문제
JPA에서 N+1 문제가 발생하는 원인을 설명하고, 해결 방법과 각 방법의 주의점을 설명해 주세요.

# 해설
N+1은 목록 조회 쿼리 1번 뒤에 연관 엔티티를 사용할 때마다 지연 로딩 쿼리가 N번 더 나가는 문제다. JPQL은 작성한 대로 SQL이 되므로 연관을 자동으로 조인하지 않으며, fetch 타입을 EAGER로 바꿔도 JPQL에서는 추가 쿼리가 나가는 시점만 달라질 뿐이다.
해결 방법으로 `join fetch`와 `@EntityGraph`는 연관을 한 쿼리로 가져온다. ToOne에는 부작용이 적지만, 컬렉션(ToMany)에 쓰면 부모 행이 자식 수만큼 늘어나 중복이 생기고(Hibernate 6 이상은 JPQL 결과에서 루트 엔티티 중복을 자동 제거), 페이징과 함께 쓰면 Hibernate 6.x~7.3은 메모리에서 페이징한다(HHH90003004). 7.4부터는 대부분의 DB에서 SQL로 처리되지만 결과 행이 부풀려지고 두 개 이상의 List(bag)는 동시에 fetch할 수 없다. `@BatchSize`와 `hibernate.default_batch_fetch_size`는 `IN` 절로 묶어 조회해 쿼리 수를 줄이는 대안이다.

# 모범답안
N+1은 먼저 목록을 조회하는 쿼리 1번이 나가고, 결과의 각 엔티티에서 연관 엔티티나 컬렉션에 접근할 때 지연 로딩 쿼리가 건마다 N번 추가로 나가는 문제입니다. JPQL은 SQL로 그대로 번역되고 엔티티에 선언한 fetch 타입으로 연관을 조인해 주지 않기 때문에, 연관을 EAGER로 바꿔도 해결되지 않고 오히려 불필요한 곳에서도 추가 쿼리가 나갑니다.

ToOne 연관은 JPQL의 `join fetch`나 Spring Data JPA의 `@EntityGraph`로 필요한 곳에서만 한 쿼리에 함께 가져오면 됩니다. 컬렉션에 fetch join을 쓰면 부모 행이 자식 수만큼 중복되어 조회될 수 있고, 페이징과 함께 쓰면 Hibernate 6.x~7.3에서는 DB에서 자르지 못하고 결과 전체를 읽어 메모리에서 페이징하며 HHH90003004 경고를 남기므로 데이터가 많을 때 위험합니다(7.4부터는 대부분 DB에서 SQL로 처리됩니다).

그래서 컬렉션에는 `@BatchSize`나 `hibernate.default_batch_fetch_size`를 설정해 지연 로딩 시 여러 부모의 컬렉션을 `IN` 절로 묶어 조회하게 하고, 쿼리 수를 N번에서 N을 배치 크기로 나눈 횟수 정도로 줄이는 방법을 씁니다. 적용 후에는 SQL 로그나 Hibernate 통계로 쿼리 수를 확인합니다.
