---
id: pc-adv-002
keyword: persistence-context
level: advanced
type: essay
rubric:
  - point: "Spring에서 주입되는 EntityManager는 공유 프록시이며, 트랜잭션이 시작되면 그 트랜잭션에 바인딩된 영속성 컨텍스트를 쓰고 트랜잭션이 끝나면 컨텍스트가 닫힌다(트랜잭션 범위)고 설명한다"
    weight: 30
  - point: "트랜잭션 밖(컨트롤러 등)에서 엔티티는 준영속이 되므로 초기화되지 않은 지연 로딩에 접근하면 LazyInitializationException이 발생한다고 설명한다"
    weight: 25
  - point: "Spring Boot의 spring.jpa.open-in-view는 기본값이 true이며, 요청 처리 전체 동안 EntityManager를 열어 두어 컨트롤러·뷰 렌더링 단계의 지연 로딩이 가능하다고 설명한다"
    weight: 25
  - point: "OSIV의 문제(뷰 렌더링 중 DB 쿼리 발생을 알리는 시작 시 경고, 영속성 컨텍스트가 길게 유지됨)와 대안(false로 설정, 트랜잭션 안에서 fetch join·DTO로 필요한 데이터를 미리 조회)을 언급한다"
    weight: 20
---
# 문제
Spring Boot 애플리케이션에서 서비스 계층 메서드가 `@Transactional`로 엔티티를 조회해 컨트롤러로 반환했을 때, `spring.jpa.open-in-view` 설정 값에 따라 지연 로딩 접근 결과가 달라집니다. Spring의 트랜잭션 범위 영속성 컨텍스트 동작과 OSIV의 기본값, 그리고 이 설정의 장단점과 대안을 설명해 주세요.

# 해설
Spring에서 `@PersistenceContext`로 주입되는 `EntityManager`는 공유 프록시이며, 호출될 때 현재 트랜잭션에 바인딩된 실제 EntityManager(영속성 컨텍스트)로 위임한다. 트랜잭션이 끝나면 트랜잭션 범위의 컨텍스트가 닫히므로, 서비스 밖으로 나간 엔티티는 준영속 상태이고 초기화되지 않은 지연 로딩 접근 시 `LazyInitializationException`이 난다.
Spring Boot는 `spring.jpa.open-in-view`가 기본 `true`여서 Open EntityManager In View 인터셉터가 요청 시작부터 응답 완료까지 EntityManager를 열어 둔다. 이 경우 트랜잭션이 끝난 뒤에도 컨트롤러·뷰에서 지연 로딩이 동작한다. 설정을 명시하지 않으면 시작 시 "database queries may be performed during view rendering"이라는 취지의 경고가 로그에 남는다(Spring Boot 4.2.0 `JpaBaseConfiguration` 소스. 참조 문서에는 없다).
이를 끄면(false) 지연 로딩이 필요한 데이터는 트랜잭션 안에서 fetch join, 엔티티 그래프, DTO 조회 등으로 미리 가져와야 한다. 기준 버전은 Spring Boot 4.2(Spring Framework 7.1, Hibernate 7.4)이며, `OpenEntityManagerInViewInterceptor` 등록과 `false`로 끄는 방법은 Boot 3.5·4.0 참조 문서에도 같은 문구로 설명되어 있다. 경고 문구는 버전에 따라 다를 수 있다.

# 모범답안
Spring이 주입하는 EntityManager는 공유 프록시로, 호출될 때 현재 트랜잭션에 묶인 실제 영속성 컨텍스트로 위임합니다. 그래서 영속성 컨텍스트의 생명주기가 트랜잭션 범위와 같고, 서비스의 @Transactional 메서드가 끝나면 컨텍스트가 닫혀 반환된 엔티티는 준영속 상태가 됩니다. 이때 컨트롤러에서 초기화되지 않은 지연 로딩 연관관계에 접근하면 LazyInitializationException이 발생합니다.

Spring Boot에서는 spring.jpa.open-in-view의 기본값이 true라서, 요청이 시작될 때부터 응답이 끝날 때까지 EntityManager가 열려 있습니다. 덕분에 트랜잭션이 끝난 뒤의 컨트롤러나 뷰 렌더링 단계에서도 지연 로딩이 동작합니다. 하지만 뷰 렌더링 중에 예기치 않은 DB 쿼리가 나갈 수 있고 영속성 컨텍스트가 길게 유지되기 때문에, Boot는 설정을 명시하지 않으면 시작 시 경고를 로그로 남깁니다.

그래서 open-in-view를 false로 두고, 트랜잭션 안에서 fetch join이나 DTO 조회로 화면에 필요한 데이터를 미리 가져오는 방식을 권장합니다.
