---
id: pc-basic-001
keyword: persistence-context
level: basic
type: choice
choices:
  - id: a
    text: "같은 애플리케이션의 모든 EntityManager가 공유하는 전역 캐시로, 엔티티를 JVM 종료 시까지 보관한다"
  - id: b
    text: "엔티티를 영속 상태로 보관·관리하는 EntityManager 단위의 작업 공간으로, 1차 캐시 역할도 한다"
  - id: c
    text: "데이터베이스 커넥션을 미리 만들어 두고 재사용하는 커넥션 풀"
  - id: d
    text: "HTTP 요청 사이에 사용자 정보를 유지하기 위해 서버가 보관하는 세션 저장소"
correct: b
---
# 문제
JPA의 영속성 컨텍스트(Persistence Context)를 가장 알맞게 설명한 것은?

# 해설
영속성 컨텍스트는 엔티티 인스턴스를 영속(managed) 상태로 보관하고 관리하는 환경이며, EntityManager마다(정확히는 EntityManager와 연결된 컨텍스트마다) 존재한다. 그 안에서 식별자로 엔티티를 찾는 1차 캐시, 변경 감지, 쓰기 지연 같은 기능이 동작한다.
EntityManager 사이에 공유되는 캐시는 2차 캐시라 부르며 영속성 컨텍스트와는 별개의 선택 기능이다. 커넥션 풀이나 HTTP 세션과는 목적이 다르다.
