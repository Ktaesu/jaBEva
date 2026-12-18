---
id: ioc-inter-002
keyword: ioc-di
level: intermediate
type: short
accepted:
  - spring.main.allow-circular-references
  - allow-circular-references
  - spring.main.allowcircularreferences
  - spring.main.allow_circular_references
  - allow_circular_references
  - allowcircularreferences
  - spring.main.allow-circular-references=true
  - spring.main.allowcircularreferences=true
---
# 문제
Spring Boot 2.6부터 기본적으로 금지된 빈 순환 참조를 다시 허용하려면 `true`로 지정해야 하는 속성의 이름은? (`spring.main.`으로 시작하는 전체 이름을 쓰세요)

# 해설
Spring Boot 2.6부터는 `spring.main.allow-circular-references`의 기본값이 `false`이므로, 빈끼리 순환 참조하면 애플리케이션 시작 시 실패한다(Spring Boot 4.2.0에서도 같은 기본 동작이다). 임시로 허용하려면 이 속성을 `true`로 두면 되지만(Boot 속성이므로 Spring Framework만 단독으로 쓸 때는 해당하지 않는다), 근본적으로는 순환이 생기지 않도록 설계를 바꾸는 것이 바람직하다.
생성자 주입 간 순환은 이 속성과 관계없이 해결되지 않고 실패한다.
