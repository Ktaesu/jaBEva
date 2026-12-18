---
id: npo-basic-004
keyword: n-plus-one
level: basic
type: choice
choices:
  - id: a
    text: "select m from Member m join m.team t"
  - id: b
    text: "select m from Member m where m.team.id is not null"
  - id: c
    text: "select m from Member m join fetch m.team"
  - id: d
    text: "select m from Member m order by m.team.name"
correct: c
---
# 문제
회원 목록과 각 회원의 팀(`@ManyToOne`, LAZY)을 함께 사용하려 한다. 추가 쿼리 없이 한 번의 쿼리로 `Member`와 `Team`을 같이 로딩하는 JPQL은?

# 해설
JPQL의 `join fetch`는 조인한 연관 엔티티를 SELECT 대상에 포함시켜 영속성 컨텍스트에 함께 채운다. 따라서 `m.team`을 나중에 사용해도 추가 쿼리가 나가지 않는다.
일반 `join`은 조건 필터링이나 정렬에는 쓰이지만 연관을 초기화하지는 않으므로, 이후 `m.team`에 접근하면 지연 로딩 쿼리가 다시 실행된다. `where`나 `order by`에서 경로를 쓰는 것도 마찬가지로 연관 엔티티를 로딩하는 것이 아니다.
