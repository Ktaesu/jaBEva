---
id: svt-inter-003
keyword: session-vs-token
level: intermediate
type: short
accepted:
  - 세션 고정
  - 세션 고정 공격
  - Session Fixation
  - Session Fixation Attack
  - 세션 픽세이션
---
# 문제
공격자가 미리 알고 있는 세션 ID를 피해자가 사용하도록 유도한 뒤, 피해자가 그 세션 ID로 로그인하면 같은 세션 ID로 피해자 계정에 접근하는 공격을 무엇이라고 하나요? (로그인 성공 시 세션 ID를 새로 발급해 방어한다)

# 해설
이 공격을 세션 고정(session fixation) 공격이라고 한다. 로그인 전후에 세션 ID가 그대로 유지되면, 공격자가 심어 둔 세션 ID가 로그인 후 인증된 세션이 되어 버린다.
방어의 핵심은 인증에 성공하는 순간 세션 ID를 새로 발급하는 것이다. Spring Security는 기본적으로 세션 고정 보호가 켜져 있어, 로그인 시 세션 ID를 변경한다. Servlet 3.1 이상 컨테이너에서 기본 전략은 `changeSessionId`(`HttpServletRequest#changeSessionId()`로 세션은 유지한 채 ID만 바꿈)이며, `sessionManagement` 설정의 `sessionFixation` 항목으로 `migrateSession`·`newSession` 등으로 바꿀 수 있다.
