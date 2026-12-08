---
id: jwt-inter-003
keyword: jwt
level: intermediate
type: short
accepted:
  - OncePerRequestFilter
  - org.springframework.web.filter.OncePerRequestFilter
---
# 문제
Spring에서 JWT 인증 필터를 직접 만들 때, 하나의 요청에 대해 필터 로직이 한 번만 실행되도록 보장해 주어 흔히 상속하는 추상 필터 클래스의 이름은? (`doFilterInternal` 메서드를 구현한다)

# 해설
`OncePerRequestFilter`(`org.springframework.web.filter` 패키지)는 요청 디스패치당 한 번만 실행되도록 보장하는 추상 클래스다. 하위 클래스는 `doFilterInternal`을 구현한다.
처음 실행될 때 "이미 필터링됨" 표시를 요청 속성(기본 이름: 필터 이름 + `.FILTERED`)에 남기므로, 같은 요청을 처리하는 도중 forward 등으로 필터를 다시 지나도 `doFilterInternal`이 중복 실행되지 않는다. 또 기본 설정에서는 비동기(ASYNC)·에러(ERROR) 디스패치에서 실행되지 않으며, 필요하면 `shouldNotFilterAsyncDispatch()`·`shouldNotFilterErrorDispatch()`를 `false`로 오버라이드해 바꿀 수 있다.
JWT 필터에서는 보통 `Authorization` 헤더에서 토큰을 꺼내 검증하고, 성공하면 `Authentication` 객체를 만들어 `SecurityContextHolder`의 `SecurityContext`에 넣은 뒤 다음 필터로 넘긴다.
