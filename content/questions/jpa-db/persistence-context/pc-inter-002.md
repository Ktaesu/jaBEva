---
id: pc-inter-002
keyword: persistence-context
level: intermediate
type: short
accepted:
  - LazyInitializationException
  - org.hibernate.LazyInitializationException
  - Lazy Initialization Exception
  - LazyInitializationException()
  - LazyInitializationException 예외
  - LazyInitializationException이다
  - 레이지이니셜라이제이션익셉션
---
# 문제
Hibernate를 JPA 구현체로 쓸 때, 영속성 컨텍스트(세션)가 닫힌 뒤 준영속 엔티티의 아직 초기화되지 않은 지연 로딩 연관관계(프록시나 컬렉션)에 접근하면 발생하는 예외의 클래스 이름은?

# 해설
지연 로딩 프록시·컬렉션은 처음 접근할 때 열려 있는 영속성 컨텍스트(세션)를 통해 데이터를 읽어 온다. 컨텍스트가 닫힌 뒤에는 이 로딩을 할 수 없어 Hibernate는 `org.hibernate.LazyInitializationException`을 던진다.
해결은 트랜잭션 안에서 필요한 연관관계를 미리 로딩(fetch join, 엔티티 그래프, DTO 조회 등)해 두거나 영속성 컨텍스트가 열려 있는 범위에서 접근하는 것이다. Open Session In View는 이 문제를 요청 범위로 넓혀 피하지만 부작용이 있다.
