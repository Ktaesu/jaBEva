---
id: ioc-inter-001
keyword: ioc-di
level: intermediate
type: short
accepted:
  - "@Primary"
  - Primary
  - "@프라이머리"
  - 프라이머리
---
# 문제
같은 타입의 빈이 여러 개 등록되어 있을 때, 별도의 한정자 없이도 해당 빈이 기본으로 우선 주입되도록 빈 클래스나 `@Bean` 메서드에 붙이는 어노테이션 이름은? (예: `@Component` 형식으로 쓰세요)

# 해설
`@Primary`는 같은 타입 후보가 여러 개일 때 우선적으로 선택될 빈을 표시한다. 주입 지점에 `@Qualifier`를 지정하면 타입 후보가 먼저 그 한정자로 좁혀지므로, `@Primary`가 아닌 빈이 선택될 수도 있다.
예를 들어 운영용 `DataSource`와 보조용 `DataSource`가 함께 있을 때 운영용에 `@Primary`를 붙이면 별도 지정 없이 운영용이 주입된다.
