---
id: bean-basic-005
keyword: bean-lifecycle
level: basic
type: choice
choices:
  - id: a
    text: "처음 `getBean()`으로 요청되거나 주입될 때까지 생성이 미뤄진다"
  - id: b
    text: "HTTP 요청이 올 때마다 새로 생성된다"
  - id: c
    text: "컨테이너 시작 시 미리 생성되며, `@Lazy`를 붙이면 처음 필요할 때까지 생성이 미뤄진다"
  - id: d
    text: "컨테이너가 종료될 때 생성된다"
correct: c
---
# 문제
별도 설정이 없는 일반적인 싱글톤 스코프 빈은 언제 생성되는가?

# 해설
싱글톤 빈은 `ApplicationContext`가 시작(refresh)되는 과정에서 미리(eager) 생성되므로 설정 오류가 애플리케이션 시작 시점에 바로 드러난다. 생성을 늦추고 싶으면 `@Lazy`를 붙이거나 지연 초기화 설정을 쓰면 처음 필요할 때 만들어진다.
요청마다 새로 만들어지는 것은 웹 스코프인 request 스코프 빈이고, 요청 시점마다 새 인스턴스를 만드는 것은 프로토타입 스코프다. 종료 시점에 싱글톤 빈이 새로 생성되지는 않으며, 종료 시에는 소멸 콜백이 호출된다.
