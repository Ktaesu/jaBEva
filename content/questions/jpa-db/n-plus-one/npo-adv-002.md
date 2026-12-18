---
id: npo-adv-002
keyword: n-plus-one
level: advanced
type: essay
rubric:
  - point: "컬렉션 fetch join에 페이징을 적용하면 부모 행 중복 때문에 LIMIT이 부모 수와 맞지 않으며, Hibernate 6.x~7.3에서는 메모리 페이징(7.4+는 SQL 서브쿼리 처리)이 되는 이유와 위험을 설명한다"
    weight: 30
  - point: "ToOne 연관은 fetch join으로 가져와 페이징하고, 컬렉션은 @BatchSize 또는 default_batch_fetch_size로 IN 절 묶음 조회하는 방안을 설명한다"
    weight: 35
  - point: "부모 식별자만 먼저 페이징 조회한 뒤 해당 id로 fetch join 조회하는 2단계 방식을 대안으로 설명한다"
    weight: 20
  - point: "SQL 로그나 통계로 쿼리 수와 페이징 쿼리(LIMIT 등)를 검증해야 한다고 설명한다"
    weight: 15
---
# 문제
`Order`(주문)가 `@OneToMany` 컬렉션 `items`와 `@ManyToOne` 연관 `member`를 가진다. 주문 목록을 20건씩 페이징해서 화면에 보여 주면서 각 주문의 회원 이름과 주문 항목도 함께 사용해야 한다. N+1을 피하면서 안전하게 페이징하는 설계를 설명해 주세요. (Hibernate 6.x~7.3 기준으로 답하세요.)

# 해설
컬렉션 fetch join은 조인 결과 행이 자식 수만큼 늘어나므로, SQL의 LIMIT을 걸면 부모 엔티티 20건이 아니라 조인된 행 20건을 자르게 된다. 이를 피하려고 Hibernate 6.x~7.3은 SQL에서 자르지 않고 전체를 읽어 메모리에서 페이징한다(HHH90003004). 7.4부터는 대부분 DB에서 페이징을 SQL로 처리하지만, ToOne은 fetch join, 컬렉션은 배치 페치로 나누는 방식은 이식성과 행 부풀림 측면에서 여전히 유용하다.
또 다른 방법은 부모 식별자만 페이징 조회한 뒤 그 id 목록으로 연관을 fetch join하는 것이다. 참고로 Hibernate에서 List 타입(bag) 컬렉션 둘 이상을 동시에 fetch join하면 `MultipleBagFetchException`이 발생하므로, 여러 컬렉션이 있을 때도 배치 페치가 편리하다. 어떤 방식이든 SQL 로그로 의도한 쿼리가 나가는지 확인한다.

# 모범답안
`items` 컬렉션을 fetch join하면 주문 한 건이 항목 수만큼 여러 행으로 조회되므로, DB의 LIMIT은 주문 20건이 아니라 조인된 행 20개를 자르게 됩니다. 그래서 Hibernate 6.x~7.3은 SQL로 자르지 않고 결과를 모두 읽어 메모리에서 페이징하며 HHH90003004 경고를 남기고, 데이터가 많으면 메모리와 성능 문제가 생깁니다.

따라서 ToOne 연관인 `member`는 `join fetch`(또는 `@EntityGraph`)로 주문 조회에 함께 가져와 DB에서 정상적으로 페이징하고, 컬렉션 `items`는 fetch join하지 않고 `@BatchSize`나 `hibernate.default_batch_fetch_size`를 설정합니다. 그러면 화면에서 `items`에 접근할 때 20개 주문의 항목이 `IN` 절 한 번으로 묶여 조회되어 쿼리가 총 2회(주문+member, items)로 줄어듭니다.

대안으로 주문 id만 먼저 페이징 조회한 다음, 그 id 목록으로 `items`를 fetch join해 조회하는 2단계 방식도 있습니다. 어느 쪽이든 SQL 로그나 Hibernate 통계로 쿼리 수와 페이징 쿼리(LIMIT 등)가 의도대로 나가는지 검증합니다.
