# JPA·DB 콘텐츠 사실 검수 (2026-12-19)

기준 버전: Spring Boot 4.2.0 dependency-versions 부록에서 확인한 Hibernate ORM 7.4.15.Final, Spring Framework 7.1.0, Spring Data JPA 4.2.0, Jakarta Persistence 3.2.0. PostgreSQL은 현재 문서(19).
1차 출처: Jakarta Persistence 명세·Javadoc, Hibernate User Guide·마이그레이션 가이드·소스, Spring Framework/Boot/Data JPA 참조 문서와 Javadoc, PostgreSQL 문서.
방법: 키워드별 하위 에이전트가 판정. 초안 작성 에이전트와 검수 에이전트는 별개다.

## 검토 때 확인해 주세요 (검수 한계)
- Hibernate 7.4 문서 페이지를 직접 받지 못해 7.4 브랜치 소스와 문서 원문(adoc)을 읽었다. 브랜치 HEAD는 7.4.15 태그가 아니므로, **컬렉션 fetch join + 페이징이 7.4에서 SQL로 처리된다는 주장**(npo 키워드·inter-003·adv-001·adv-002)은 7.4.15 태그 기준으로 한 번 더 확인하면 좋다.
- 시작 시 open-in-view 경고 문구는 참조 문서가 아니라 Spring Boot 4.2.0 소스(`JpaBaseConfiguration`)에서 확인했다.
- ACID 정의 같은 교과서적 정의는 지정 1차 출처가 없어 정의로 취급했다.

## persistence-context
| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 | NEEDS EDIT | 쓰기 지연의 예외(IDENTITY), AUTO flush 조건, open-in-view 경고 조건 | Hibernate UG(identifiers), 명세 3.11.2, Boot 소스 | 반영 |
| pc-basic-001~004 | CORRECT | 1차 캐시·동일성·준영속·변경 감지 | 명세 7.1, 7.7.2, Hibernate Session Javadoc | 없음 |
| pc-basic-005 | NEEDS EDIT | open-in-view 기본값 true, 시작 경고 | Boot 4.2 참조 문서, `JpaBaseConfiguration` | 버전·출처·"명시하지 않은 기본 상태" 반영 |
| pc-inter-001 | NEEDS EDIT | merge 의미(명세와 Hibernate 동작 구분), persist+준영속 예외 | 명세 3.3.2, 3.3.7.1, Hibernate 7.4 소스 | 해설 교체, 허용 답안 추가 |
| pc-inter-002 | NEEDS EDIT | 정답 LazyInitializationException | Hibernate Javadoc | 존재하지 않는 `LazyInitException` 제거 |
| pc-inter-003 | NEEDS EDIT | COMMIT은 "커밋 시에만"이 아님 | FlushModeType 3.2 Javadoc, 명세 3.11.2 | 해설·문제에 3.2 명시, 허용 답안 추가 |
| pc-adv-001 | NEEDS EDIT | flush 순서(ActionQueue), AUTO 표현 | Hibernate 7.4 Flushing.adoc, 명세 3.11.2 | 버전·IDENTITY 예외 반영 |
| pc-adv-002 | NEEDS EDIT | 생성자 주입 근거 없음, 경고 출처, 버전 | Spring 7.1 JPA 문서, Boot 소스 | "생성자" 삭제, 출처·버전 반영 |

## n-plus-one
| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 | NEEDS EDIT | 컬렉션 fetch join + 페이징을 무조건 메모리 페이징으로 서술 | Hibernate 7.4 마이그레이션 가이드 "Limits and fetch joins" | 버전 한정 반영 |
| npo-basic-001, 002, 004, 005 | CORRECT | N+1 정의, 기본 fetch 타입, join fetch, 로거·통계 속성 이름 | Jakarta Persistence 3.2, Hibernate UG, 소스 | 없음 |
| npo-basic-003 | CORRECT | JPQL은 정적 EAGER 계획을 조인으로 쓰지 않음 | Hibernate UG "Direct fetching vs. entity queries" | em.find 서술을 Hibernate 동작으로 한정 |
| npo-inter-001 | NEEDS EDIT | 하이픈 속성명은 유효하지 않음 | Boot how-to(속성은 정확히 일치, relaxed binding 없음) | 허용 답안에서 제거, 해설 보강 |
| npo-inter-002 | CORRECT | @EntityGraph value/type/attributePaths | Spring Data JPA 4.2.0 소스 | 없음 |
| npo-inter-003 | INCORRECT (참조 버전) | HHH90003004 메모리 페이징이 7.4에서도 기본이라는 전제 | Hibernate 7.4 마이그레이션 가이드, QueryLogging | 문제·해설에 "6.x~7.3" 명시 |
| npo-adv-001 | NEEDS EDIT | 메모리 페이징 서술 버전 한정, 루트 엔티티 자동 중복 제거는 정확 | 6.0 마이그레이션 가이드 "DISTINCT" | 루브릭 3, 해설, 모범답안 수정 |
| npo-adv-002 | NEEDS EDIT | 메모리 페이징 버전 한정, 쿼리 수 "1+1+1"은 2회가 정확, MultipleBagFetchException은 7.4에도 존재 | Hibernate 7.4 소스 | 문제에 6.x~7.3 기준 명시, 루브릭 1·해설·모범답안 수정 |

## transaction
| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 | NEEDS EDIT | PostgreSQL 버전, 프록시 설명(AspectJ 모드 예외) | Spring 7.1 참조, PostgreSQL 19 | 반영 |
| tx-basic-001~005 | CORRECT | ACID, 더티 리드, 기본 롤백 규칙, 자기 호출, readOnly는 힌트 | Spring 7.1 참조·Javadoc, PostgreSQL 19 | 없음 |
| tx-inter-001 | NEEDS EDIT | REQUIRES_NEW 의미는 정확, 보류 지원·커넥션 풀 주의 누락 | Propagation Javadoc | 허용 답안·해설 보강 |
| tx-inter-002 | NEEDS EDIT | `rollbackFor`는 Spring `@Transactional` 속성, `rollbackOn`은 다른 곳 | Transactional Javadoc | 문제에 Spring 어노테이션 명시, 중복 답안 제거 |
| tx-inter-003 | NEEDS EDIT | 팬텀 리드, PostgreSQL REPEATABLE READ는 팬텀 불허 | PostgreSQL 19 transaction-iso | 버전 명시, 답안 추가 |
| tx-adv-001 | NEEDS EDIT | PostgreSQL 기본 격리·READ UNCOMMITTED 동작 | PostgreSQL 19 | "문서 19 기준" 명시 |
| tx-adv-002 | NEEDS EDIT | 문제는 원인 두 가지를 열어 두었는데 루브릭은 고정 | Spring 7.1 참조 | 문제에 두 경우를 명시 |
