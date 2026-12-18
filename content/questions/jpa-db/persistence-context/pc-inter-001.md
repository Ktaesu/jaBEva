---
id: pc-inter-001
keyword: persistence-context
level: intermediate
type: short
accepted:
  - merge
  - merge()
  - em.merge
  - em.merge()
  - em.merge(entity)
  - entityManager.merge
  - entityManager.merge()
  - EntityManager.merge
  - EntityManager.merge()
  - merge 메서드
  - merge 메소드
  - merge()메서드
  - 머지
  - merge()메소드
  - entityManager.merge(entity)
  - EntityManager.merge(entity)
  - merge(entity)
  - em.merge(member)
---
# 문제
준영속(detached) 엔티티의 상태를 영속성 컨텍스트가 관리하는 인스턴스에 복사하고, 그 영속 인스턴스를 반환하는 `EntityManager`의 메서드 이름은? (인자로 넘긴 준영속 인스턴스 자체는 영속 상태가 되지 않는다.)

# 해설
`merge()`는 전달받은 엔티티의 상태를 같은 식별자를 가진 영속 인스턴스에 복사하고 그 영속 인스턴스를 반환한다(Jakarta Persistence 3.2 명세 3.3.7.1: 준영속 X의 상태를 같은 식별자의 기존 영속 인스턴스 X'에 복사하며, 없으면 새 영속 복사본 X'를 만든다). Hibernate는 영속성 컨텍스트에 없으면 DB에서 조회해 그 인스턴스에 복사한다. 반환값을 사용해야 하며, 인자로 넘긴 객체는 계속 준영속 상태다.
`persist()`는 새 엔티티를 영속 상태로 만드는 메서드다. 준영속 엔티티에 호출하면 명세상 `EntityExistsException`이 던져질 수 있고(호출 시점 또는 flush·커밋 시점), Hibernate 7.4는 호출 시 "Detached entity passed to persist: ..." 메시지의 `EntityExistsException`을 던진다. 메시지 문구는 버전에 따라 다를 수 있다.
