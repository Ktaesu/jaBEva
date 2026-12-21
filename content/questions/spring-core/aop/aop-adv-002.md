---
id: aop-adv-002
keyword: aop
level: advanced
type: essay
rubric:
  - point: "Spring AOP는 프록시 기반 런타임 위빙으로 스프링 빈의 메서드 실행 지점만 지원하고, AspectJ는 컴파일 타임·로드 타임 위빙으로 필드 접근·생성자 등 더 넓은 조인 포인트를 지원한다고 비교한다"
    weight: 30
  - point: "Spring AOP의 한계(자기 호출 미적용, 스프링 빈이 아닌 객체 불가, private 메서드와 CGLIB에서의 final 클래스·메서드 불가)를 설명한다"
    weight: 25
  - point: "JDK 동적 프록시는 인터페이스를 구현해 프록시를 만들어 인터페이스 타입으로만 주입 가능하고, CGLIB는 대상 클래스를 상속해 만들어 final 클래스·메서드에 적용할 수 없다고 설명한다"
    weight: 25
  - point: "Spring Boot의 기본값(spring.aop.proxy-target-class=true, CGLIB)과 그 이유 또는 AspectJ 도입이 필요한 상황을 설명한다"
    weight: 20
---
# 문제
Spring AOP와 AspectJ의 차이를 설명하고, Spring AOP에서 JDK 동적 프록시와 CGLIB 프록시의 차이 및 Spring Boot의 기본 선택을 설명해 주세요.

# 해설
Spring AOP는 런타임 프록시 기반이라 설정이 간단하지만 스프링 빈의 메서드 실행 지점만 대상으로 하고 자기 호출은 적용되지 않는다. AspectJ는 컴파일 타임이나 로드 타임에 바이트코드를 위빙하므로 필드 접근, 생성자, 스프링 밖 객체까지 적용할 수 있고 프록시 제약도 없지만 빌드나 JVM 설정이 필요하다.
JDK 동적 프록시는 인터페이스를 구현한 프록시를 만들어 인터페이스 타입으로만 다룰 수 있고, CGLIB는 클래스를 상속하는 프록시라 final 클래스나 final 메서드는 가로챌 수 없다. Spring Boot(4.2, Spring Framework 7.1 기준)는 `spring.aop.proxy-target-class=true`가 기본이라 인터페이스가 있어도 CGLIB를 쓴다.

# 모범답안
Spring AOP는 런타임에 프록시를 만들어 호출을 가로채는 방식이어서 설정이 간단하고 스프링 컨테이너와 잘 통합되지만, 스프링 빈의 메서드 실행 지점만 대상으로 합니다. 같은 클래스 내부 호출(자기 호출)에는 적용되지 않고, 스프링 빈이 아닌 객체나 private 메서드는 대상이 아니며, CGLIB에서는 final 클래스·메서드를 가로챌 수 없습니다.

AspectJ는 컴파일 타임이나 로드 타임에 바이트코드를 직접 위빙하므로 필드 접근, 생성자 실행, 스프링이 관리하지 않는 객체까지 적용할 수 있고 프록시 제약도 없습니다. 대신 별도 컴파일러나 JVM 에이전트 설정이 필요해 복잡하므로, 이런 지점이 꼭 필요할 때만 도입합니다.

Spring AOP 안에서 JDK 동적 프록시는 대상이 구현한 인터페이스를 기반으로 프록시를 만들어 인터페이스 타입으로만 주입받을 수 있고, 구체 클래스 타입으로는 주입할 수 없습니다. CGLIB는 대상 클래스를 상속한 프록시를 만들어 인터페이스가 없어도 되지만 final 클래스·메서드에는 적용되지 않습니다. Spring Boot 4.2는 `spring.aop.proxy-target-class=true`가 기본이라 인터페이스 구현 여부와 무관하게 일관되게 동작하고, 구체 클래스 타입으로 주입받아도 오류가 나지 않습니다.
