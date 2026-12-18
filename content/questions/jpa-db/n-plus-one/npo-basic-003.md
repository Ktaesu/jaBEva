---
id: npo-basic-003
keyword: n-plus-one
level: basic
type: choice
choices:
  - id: a
    text: "연관이 자동 조인되지 않아 Team 조회용 추가 SELECT가 나갈 수 있다"
  - id: b
    text: "EAGER이므로 JPQL이 항상 Team을 조인해 쿼리 1번으로 가져온다"
  - id: c
    text: "Team은 프록시로만 채워지므로 추가 쿼리는 실행되지 않는다"
  - id: d
    text: "EAGER와 JPQL을 함께 쓰면 예외가 발생해 실행할 수 없다"
correct: a
---
# 문제
`Member`가 `@ManyToOne(fetch = FetchType.EAGER) Team team`을 가질 때, `select m from Member m`을 JPQL로 실행하면 일반적으로 어떤 일이 일어나는가? (배치 페치 등 별도 설정은 없다고 가정한다)

# 해설
JPQL은 작성한 쿼리가 거의 그대로 SQL로 번역되며, 엔티티에 선언된 fetch 타입을 보고 연관을 조인해 주지 않는다. 그래서 `Member`만 먼저 조회한 뒤, `EAGER`인 `Team`을 채우기 위해 영속성 컨텍스트에 없는 Team마다 추가 SELECT가 실행된다.
따라서 `EAGER`로 바꾸는 것은 JPQL에서 N+1의 해결책이 아니다. 연관을 가져올 시점이 바뀔 뿐 쿼리 횟수는 줄지 않고, 오히려 필요하지 않은 곳에서도 항상 로딩되는 부작용이 생긴다. 반면 Hibernate에서는 `em.find()`처럼 식별자로 직접 조회할 때 EAGER 설정이 `LEFT OUTER JOIN`으로 반영된다.
