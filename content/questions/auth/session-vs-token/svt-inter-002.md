---
id: svt-inter-002
keyword: session-vs-token
level: intermediate
type: short
accepted:
  - Sticky Session
  - Sticky Sessions
  - 스티키 세션
  - Session Affinity
  - 세션 어피니티
  - 세션 어피니티(Session Affinity)
  - 스티키 세션(Sticky Session)
  - Sticky-Session
  - Session Persistence
  - 세션 퍼시스턴스
---
# 문제
세션을 각 서버 메모리에 저장하는 구조에서, 로드밸런서가 같은 클라이언트의 요청을 항상 처음 처리한 같은 서버로 보내도록 고정하는 방식을 무엇이라고 하나요?

# 해설
이 방식을 sticky session(스티키 세션) 또는 session affinity(세션 어피니티)라고 하며, 로드밸런서 제품에 따라 session persistence라고 부르기도 한다. 로드밸런서는 쿠키나 클라이언트 IP 등을 기준으로 같은 서버를 선택한다.
구현이 간단하지만, 특정 서버에 부하가 몰릴 수 있고 그 서버가 장애로 내려가면 해당 서버의 세션이 모두 사라진다는 한계가 있다. 그래서 Redis 같은 공유 세션 저장소를 쓰거나 stateless 토큰 방식을 택하기도 한다.
참고로 이름이 비슷한 "세션 고정(session fixation)"은 공격 기법의 이름이므로 이 문제의 정답이 아니다.
