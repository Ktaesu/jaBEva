---
id: npo-basic-005
keyword: n-plus-one
level: basic
type: choice
choices:
  - id: a
    text: "컴파일 시점에 JPA가 N+1 발생 코드를 오류로 알려 준다"
  - id: b
    text: "SQL 로그나 Hibernate 통계로 반복되는 SELECT를 확인한다"
  - id: c
    text: "쿼리 하나의 EXPLAIN만 보면 반복 호출 여부까지 알 수 있다"
  - id: d
    text: "엔티티 클래스에 @Entity가 붙어 있는지 확인하면 충분하다"
correct: b
---
# 문제
N+1 문제가 발생하는지 확인하는 방법으로 가장 적절한 것은?

# 해설
N+1은 쿼리 한 개가 느린 문제가 아니라 같은 모양의 쿼리가 반복 실행되는 문제이므로, 실제로 나간 SQL을 봐야 알 수 있다. SQL 로깅(예: Hibernate의 SQL 로그 카테고리 `org.hibernate.SQL`)으로 한 요청 동안의 쿼리를 확인하거나, Hibernate 통계(`hibernate.generate_statistics`)로 실행된 쿼리 수를 세어 볼 수 있다. 테스트에서 쿼리 수를 단언하는 방식도 쓴다.
컴파일러나 JPA는 N+1을 자동으로 막거나 경고해 주지 않고, 단일 쿼리의 EXPLAIN은 그 쿼리가 몇 번 호출되는지 알려 주지 못한다.
