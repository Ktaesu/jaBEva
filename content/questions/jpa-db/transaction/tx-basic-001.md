---
id: tx-basic-001
keyword: transaction
level: basic
type: choice
choices:
  - id: a
    text: "트랜잭션이 끝난 뒤 커밋된 데이터가 장애가 나도 사라지지 않는 성질"
  - id: b
    text: "동시에 실행되는 트랜잭션이 서로의 중간 결과에 영향을 받지 않는 성질"
  - id: c
    text: "트랜잭션 안의 작업이 모두 반영되거나 하나도 반영되지 않는 성질"
  - id: d
    text: "트랜잭션 전후에 데이터가 정의된 제약 조건을 만족하는 상태를 유지하는 성질"
correct: c
---
# 문제
ACID 중 원자성(Atomicity)을 가장 알맞게 설명한 것은?

# 해설
원자성은 트랜잭션에 묶인 작업이 전부 성공해 반영(커밋)되거나, 중간에 실패하면 전부 취소(롤백)되어 아무것도 반영되지 않는 "all or nothing" 성질이다. 예를 들어 계좌 이체에서 출금만 되고 입금이 안 되는 상태는 허용되지 않는다.
a는 지속성(Durability), b는 격리성(Isolation), d는 일관성(Consistency)에 대한 설명이다.
