---
id: pc-basic-003
keyword: persistence-context
level: basic
type: choice
choices:
  - id: a
    text: "두 번째 조회는 1차 캐시에서 같은 인스턴스를 돌려주므로 두 참조는 ==로 같고, 두 번째 SELECT는 나가지 않는다"
  - id: b
    text: "두 번째 조회도 SELECT를 실행하며, 값은 같지만 서로 다른 인스턴스가 반환된다"
  - id: c
    text: "같은 식별자를 두 번 조회하면 중복 조회로 간주되어 예외가 발생한다"
  - id: d
    text: "두 번째 조회부터는 항상 데이터베이스와 무관하게 null을 반환한다"
correct: a
---
# 문제
하나의 영속성 컨텍스트 안에서 `em.find(Member.class, 1L)`을 두 번 호출했다. 첫 호출에서 이미 해당 엔티티가 로딩되었다면 결과로 알맞은 것은?

# 해설
영속성 컨텍스트는 식별자(엔티티 타입 + id)당 하나의 인스턴스만 관리한다. 두 번째 `find`는 1차 캐시에 있는 인스턴스를 그대로 반환하므로 `==` 비교가 true이고(동일성 보장), 보통 추가 SELECT도 실행되지 않는다.
이 동일성은 같은 영속성 컨텍스트 안에서만 보장된다. 다른 EntityManager(다른 트랜잭션)에서 조회한 인스턴스는 서로 다른 객체다.
