---
id: ioc-basic-004
keyword: ioc-di
level: basic
type: choice
choices:
  - id: a
    text: "생성자가 하나뿐이어도 `@Autowired`가 없으면 파라미터에 `null`이 주입된다"
  - id: b
    text: "빈 클래스의 생성자가 하나뿐이면 `@Autowired`를 생략해도 그 생성자로 의존성이 주입된다"
  - id: c
    text: "`@Autowired`를 생략하려면 반드시 `@Primary`를 함께 붙여야 한다"
  - id: d
    text: "생성자가 하나뿐이면 컨테이너는 기본 생성자를 만들어 필드 주입으로 처리한다"
correct: b
---
# 문제
다음처럼 생성자가 하나뿐인 스프링 빈 클래스에서 `@Autowired`를 생략하면 어떻게 되는가?

```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
}
```

# 해설
Spring Framework 4.3부터 빈 클래스에 생성자가 하나뿐이면 `@Autowired`가 없어도 그 생성자가 자동으로 의존성 주입 대상이 된다(Spring Boot 4.2.0이 사용하는 Spring Framework 7.1.0에서도 동일하다). 일반 클래스에서 생성자가 둘 이상이면 `@Autowired`로 사용할 생성자를 지정해야 하고, 지정이 없을 때는 기본(인자 없는) 생성자가 있으면 그것이 쓰인다(Java record처럼 canonical 생성자가 있는 경우는 결과가 다를 수 있다).
`null`이 주입되거나 `@Primary`가 필요하다는 설명은 틀리며, 컨테이너가 임의로 필드 주입으로 바꾸는 일도 없다.
