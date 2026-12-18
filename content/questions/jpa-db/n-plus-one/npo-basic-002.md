---
id: npo-basic-002
keyword: n-plus-one
level: basic
type: choice
choices:
  - id: a
    text: "@ManyToOne과 @OneToMany 모두 기본 fetch 타입이 LAZY다"
  - id: b
    text: "@ManyToOne과 @OneToMany 모두 기본 fetch 타입이 EAGER다"
  - id: c
    text: "@ManyToOne은 LAZY, @OneToMany는 EAGER가 기본이다"
  - id: d
    text: "@ManyToOne은 EAGER, @OneToMany는 LAZY가 기본이다"
correct: d
---
# 문제
Jakarta Persistence(JPA) 사양에서 연관관계 애노테이션의 기본 fetch 타입으로 올바른 것은?

# 해설
JPA 사양의 기본값은 `@ManyToOne`, `@OneToOne` 같은 ToOne 연관은 `EAGER`, `@OneToMany`, `@ManyToMany` 같은 ToMany 연관은 `LAZY`다.
그래서 `@ManyToOne`을 기본값 그대로 두면 JPQL로 조회할 때 연관 엔티티를 위한 추가 쿼리가 나가 N+1이 생길 수 있다. 실무에서는 ToOne 연관도 `fetch = FetchType.LAZY`로 명시하고, 필요한 곳에서만 fetch join 등으로 함께 가져오는 방식을 많이 쓴다.
