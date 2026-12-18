---
id: persistence-context
category: jpa-db
name: 영속성 컨텍스트
order: 1
---
영속성 컨텍스트(Persistence Context)는 엔티티 인스턴스를 영속 상태로 보관·관리하는 EntityManager 단위의 작업 공간이다. 같은 컨텍스트 안에서는 식별자가 같은 엔티티가 항상 같은 인스턴스이고(동일성 보장), 한 번 읽은 엔티티는 1차 캐시에서 재사용된다.

- 엔티티 상태: 비영속(new/transient), 영속(managed), 준영속(detached), 삭제(removed). persist()는 새 엔티티를 영속 상태로 만들고, merge()는 준영속 엔티티의 상태를 영속 인스턴스에 복사해 그 인스턴스를 반환한다.
- 영속 엔티티는 변경 감지(dirty checking)의 대상이다. flush 시점에 로딩 때의 상태와 비교해 달라졌으면 UPDATE를 보내므로 save 호출이 없어도 된다. SQL은 쓰기 지연으로 쌓였다가 flush(커밋 시, 기본 FlushModeType.AUTO에서는 쿼리 결과에 영향을 줄 변경이 있을 때 쿼리 실행 전)에 전송된다(IDENTITY 키 전략은 예외).
- 컨텍스트가 닫힌 뒤 엔티티는 준영속이 되고, 초기화되지 않은 지연 로딩에 접근하면 LazyInitializationException이 난다.
- Spring은 공유 EntityManager 프록시로 트랜잭션 범위의 컨텍스트를 쓴다. Spring Boot는 spring.jpa.open-in-view가 기본 true라 웹 요청 전체에서 컨텍스트가 열려 있고, 이 값을 명시하지 않으면 시작 시 경고를 로그로 남긴다.
