---
id: tx-adv-002
keyword: transaction
level: advanced
type: essay
rubric:
  - point: "@Transactional이 프록시 기반이며 프록시를 거친 외부 호출만 가로챈다는 원리를 설명한다"
    weight: 25
  - point: "같은 클래스 내부 호출(self-invocation)에서는 @Transactional이 적용되지 않으므로 REQUIRES_NEW 같은 설정도 무시된다는 점과 해결책(별도 빈 분리, AspectJ 모드 등)을 설명한다"
    weight: 30
  - point: "기본 롤백 규칙(RuntimeException·Error만 롤백, 체크 예외는 커밋)과 rollbackFor로 바꾸는 방법을 설명한다"
    weight: 25
  - point: "전파 속성 REQUIRED(기본, 기존 트랜잭션 참여)와 REQUIRES_NEW(기존 트랜잭션 보류 후 새로 시작)의 차이를 설명한다"
    weight: 20
---
# 문제
Spring에서 `@Transactional`을 붙였는데도 기대한 대로 롤백되거나 새 트랜잭션이 시작되지 않는 대표적인 경우로, (1) 같은 클래스 안에서 다른 `@Transactional` 메서드를 호출하는 경우와 (2) 체크 예외가 발생하는 경우가 있습니다. 각각 왜 그런지 원리와 해결 방법을 설명해 주세요. 그리고 전파 속성 REQUIRED와 REQUIRES_NEW의 차이도 함께 설명해 주세요.

# 해설
첫째 원인은 프록시 모델이다. Spring Framework 참조 문서(7.x 기준)는 프록시 모드에서 프록시를 통해 들어오는 외부 호출만 가로채며, 같은 객체 안에서 다른 메서드를 부르는 자기 호출은 대상 메서드에 `@Transactional`이 있어도 실제 트랜잭션이 만들어지지 않는다고 설명한다. 호출되는 메서드를 다른 빈으로 분리해 주입받아 호출하거나, 자기 호출도 감싸는 AspectJ 모드를 쓰면 해결된다.
둘째 원인은 기본 롤백 규칙이다. `RuntimeException`과 `Error`에서만 롤백하고 체크 예외에서는 롤백하지 않아 그대로 커밋된다. `rollbackFor`로 롤백 대상 예외를 지정한다.
전파 속성의 기본값 REQUIRED는 진행 중인 트랜잭션이 있으면 참여하고 없으면 새로 시작한다. REQUIRES_NEW는 진행 중인 트랜잭션을 보류하고 항상 독립적인 새 트랜잭션을 시작하므로 안쪽과 바깥쪽이 따로 커밋·롤백된다. 자기 호출에서는 프록시를 거치지 않아 이 설정도 적용되지 않는다.

# 모범답안
첫 번째 원인은 자기 호출입니다. @Transactional은 프록시가 메서드 호출을 가로채 트랜잭션을 시작하고 끝내는 방식이라, 프록시를 거치는 외부 호출만 적용됩니다. 같은 클래스 안에서 this로 다른 @Transactional 메서드를 호출하면 프록시를 거치지 않아 트랜잭션이 만들어지지 않고, REQUIRES_NEW 같은 속성도 무시됩니다. 해결하려면 호출되는 메서드를 별도 빈으로 분리해 주입받아 호출하거나, 자기 호출까지 적용되는 AspectJ 모드를 사용합니다.

두 번째 원인은 기본 롤백 규칙입니다. 기본값은 RuntimeException과 Error에서만 롤백하고, 체크 예외가 던져지면 롤백하지 않고 커밋됩니다. 체크 예외에서도 롤백하려면 rollbackFor = Exception.class처럼 롤백 대상 예외를 지정합니다.

전파 속성 REQUIRED는 기본값으로, 이미 진행 중인 트랜잭션이 있으면 거기에 참여하고 없을 때만 새로 시작합니다. 그래서 안쪽에서 롤백이 결정되면 전체가 함께 롤백됩니다. REQUIRES_NEW는 진행 중인 트랜잭션을 보류하고 항상 새 트랜잭션을 시작하므로, 안쪽과 바깥쪽이 서로 독립적으로 커밋하거나 롤백합니다.
