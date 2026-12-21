---
id: aop-adv-001
keyword: aop
level: advanced
type: essay
rubric:
  - point: "Spring AOP가 런타임에 대상 빈을 감싸는 프록시(JDK 동적 프록시 또는 CGLIB)를 만들어 호출을 가로채 Advice를 적용하며 대상 객체에 호출을 위임하는 구조임을 설명한다"
    weight: 25
  - point: "같은 클래스 내부에서 this로 메서드를 호출하면 프록시를 거치지 않고 대상 객체를 직접 호출하므로 @Transactional 같은 Advice가 적용되지 않는다고 설명한다"
    weight: 30
  - point: "유효한 해결책을 하나 이상 설명한다(대상 메서드를 별도 빈으로 분리해 주입받아 호출하는 방법이 가장 권장되는 구조 개선이다)"
    weight: 25
  - point: "그 밖의 해결책으로 자기 자신의 프록시 주입, AopContext.currentProxy()(exposeProxy 필요), AspectJ 위빙 중 하나 이상을 단점이나 제약과 함께 언급한다"
    weight: 20
---
# 문제
Spring AOP가 동작하는 원리를 설명하고, 같은 클래스 안에서 `@Transactional` 메서드를 `this`로 호출하면 트랜잭션이 적용되지 않는 이유와 해결 방법을 설명해 주세요.

# 해설
Spring AOP는 런타임에 대상 빈을 감싸는 프록시(인터페이스 기반 JDK 동적 프록시 또는 CGLIB 서브클래스, Spring Boot 4.2 기준 기본은 CGLIB)를 만들고, 프록시가 호출을 가로채 Advice를 적용하면서 대상 객체에 위임한다. 따라서 Advice는 프록시를 통과하는 호출에만 적용된다.
같은 클래스 안에서 `this.method()`로 호출하면 프록시가 아닌 대상 객체 자신을 직접 호출하므로 Advice가 빠진다. 가장 흔한 해결은 메서드를 다른 빈으로 분리하는 것이고, 자기 자신 주입, `AopContext.currentProxy()`(`exposeProxy = true` 필요, 코드가 Spring AOP에 종속됨), AspectJ 위빙도 쓸 수 있다.

# 모범답안
Spring AOP는 런타임에 대상 빈을 감싸는 프록시를 만드는 방식입니다. 인터페이스가 있으면 JDK 동적 프록시, 아니면 CGLIB로 서브클래스 프록시를 만들며 Spring Boot 4.2에서는 `spring.aop.proxy-target-class=true`가 기본이라 CGLIB를 씁니다. 외부에서 빈을 호출하면 프록시가 호출을 가로채 트랜잭션 같은 Advice를 적용하면서 실제 대상 객체에 호출을 위임합니다.

문제는 같은 클래스 안에서 `this.method()`로 호출할 때입니다. 이미 대상 객체 내부에 있으므로 호출이 프록시를 거치지 않고 바로 대상의 메서드로 가서, `@Transactional` 같은 Advice가 적용되지 않습니다(자기 호출 문제).

해결책으로 가장 권장되는 것은 해당 메서드를 별도의 빈으로 분리하고 주입받아 호출하는 것입니다. 이러면 호출이 프록시를 통과합니다. 그 밖에 자기 자신의 프록시를 주입받아 호출하는 방법, `exposeProxy = true`로 설정하고 `AopContext.currentProxy()`를 쓰는 방법이 있지만 구조가 어색하거나 코드가 Spring AOP에 종속된다는 단점이 있습니다. 근본적으로 프록시 제약을 없애려면 컴파일 타임·로드 타임 위빙을 하는 AspectJ를 쓸 수도 있습니다.
