---
id: bean-inter-003
keyword: bean-lifecycle
level: intermediate
type: short
accepted:
  - BeanPostProcessor
  - org.springframework.beans.factory.config.BeanPostProcessor
  - 빈포스트프로세서
  - 빈후처리기
---
# 문제
`postProcessBeforeInitialization`과 `postProcessAfterInitialization` 두 메서드를 가지며, 컨테이너가 만든 일반 빈 인스턴스의 초기화 전후에 개입해 빈을 가공하거나 프록시로 교체할 수 있게 하는 인터페이스의 이름은?

# 해설
`BeanPostProcessor`는 빈 인스턴스를 대상으로 초기화 콜백 전후에 호출된다. `@PostConstruct` 처리와 AOP 프록시 생성도 이 인터페이스를 구현한 후처리기가 담당하며, 프록시는 보통 `postProcessAfterInitialization` 단계에서 만들어진다.
빈 정의(메타데이터)를 수정하는 `BeanFactoryPostProcessor`와 혼동하기 쉬운데, 그쪽은 일반적으로 대상 빈 인스턴스가 만들어지기 전에 빈 정의를 처리하며 메서드 이름도 다르다(후처리기가 `getBean()`을 호출하면 그 빈은 일찍 만들어질 수 있다).
