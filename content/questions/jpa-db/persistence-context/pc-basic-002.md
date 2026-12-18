---
id: pc-basic-002
keyword: persistence-context
level: basic
type: choice
choices:
  - id: a
    text: "비영속(new/transient) 상태가 된다"
  - id: b
    text: "계속 영속(managed) 상태로 남는다"
  - id: c
    text: "삭제(removed) 상태가 되어 다음 flush 때 DELETE가 실행된다"
  - id: d
    text: "준영속(detached) 상태가 되어 더 이상 변경 감지의 대상이 아니다"
correct: d
---
# 문제
트랜잭션 안에서 엔티티를 조회한 뒤 트랜잭션이 끝나 그 트랜잭션 범위의 영속성 컨텍스트가 닫혔다. 이때 이미 조회해 둔 엔티티 인스턴스의 상태는?

# 해설
영속성 컨텍스트가 닫히거나 `detach()`, `clear()`가 호출되면 그 안에서 관리되던 엔티티는 식별자는 있지만 컨텍스트에서 관리되지 않는 준영속(detached) 상태가 된다. 준영속 엔티티는 변경 감지와 flush의 대상이 아니며, 변경해도 자동으로 UPDATE되지 않는다.
비영속은 아직 컨텍스트와 연결된 적이 없는 새 인스턴스의 상태이고, 삭제 상태는 `remove()`를 호출했을 때의 상태다.
