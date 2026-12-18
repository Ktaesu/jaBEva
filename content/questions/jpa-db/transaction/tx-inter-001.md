---
id: tx-inter-001
keyword: transaction
level: intermediate
type: short
accepted:
  - REQUIRES_NEW
  - Propagation.REQUIRES_NEW
  - REQUIRES-NEW
  - requires new
  - PROPAGATION_REQUIRES_NEW
  - requiresnew
  - "@Transactional(propagation=Propagation.REQUIRES_NEW)"
  - propagation=Propagation.REQUIRES_NEW
---
# 문제
Spring 트랜잭션 전파 속성 중, 이미 진행 중인 트랜잭션이 있어도 그것을 보류(suspend)하고 항상 독립적인 새 트랜잭션을 시작하는 값의 이름은? (`Propagation` enum 상수명으로 답하세요.)

# 해설
`REQUIRES_NEW`는 기존 트랜잭션이 있으면 잠시 중단하고 새 물리 트랜잭션을 시작한다. 안쪽 트랜잭션은 바깥과 별개로 커밋·롤백되므로, 바깥이 롤백되어도 안쪽 커밋 결과는 남는다. 감사 로그 기록처럼 본 작업의 성패와 무관하게 남겨야 하는 작업에 쓴다.
기본값인 `REQUIRED`는 기존 트랜잭션이 있으면 그것에 참여하고 없을 때만 새로 시작한다. `REQUIRES_NEW`는 프록시를 거쳐야 적용되므로 같은 클래스 안의 자기 호출로는 동작하지 않는다.
참고로 트랜잭션 보류는 모든 트랜잭션 매니저에서 기본 제공되지는 않는다(예: `JtaTransactionManager`는 별도 설정이 필요하다). 또 바깥 트랜잭션이 커넥션을 유지한 채 안쪽이 새 커넥션을 얻으므로 커넥션 풀이 작으면 고갈·데드락 위험이 있다(Spring Framework 7.x 기준).
