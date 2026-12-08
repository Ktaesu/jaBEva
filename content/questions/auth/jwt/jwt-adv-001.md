---
id: jwt-adv-001
keyword: jwt
level: advanced
type: essay
rubric:
  - point: Access Token은 수명을 짧게, Refresh Token은 길게 두어 탈취 피해 범위를 줄인다는 분리 이유를 설명한다
    weight: 30
  - point: Refresh Token을 서버 측(DB 등)에 저장해 폐기(revoke)할 수 있게 하는 방안을 설명한다
    weight: 25
  - point: Refresh Token 회전(rotation)과 이미 사용된 토큰 재사용 감지 시 토큰 계열 전체를 폐기하는 방식을 설명한다
    weight: 25
  - point: 클라이언트 저장 위치(HttpOnly·Secure 쿠키 등)와 XSS/CSRF 같은 보안 고려사항을 언급한다
    weight: 20
---
# 문제
JWT 기반 인증에서 Access Token과 Refresh Token을 분리해 사용하는 이유를 설명하고, Refresh Token이 탈취되는 상황에 대비한 설계 방안을 서술하시오.

# 해설
JWT는 서버가 상태를 저장하지 않고 검증하므로 만료 전에 무효화하기 어렵다. 그래서 Access Token의 수명을 짧게(분 단위) 유지하고, 새 Access Token 발급에만 쓰이는 Refresh Token을 별도로 둔다.
Refresh Token은 서버에 저장·관리해 폐기할 수 있어야 하며, 사용할 때마다 새 Refresh Token으로 교체(rotation)하고 이미 사용된 토큰이 다시 제출되면 탈취로 간주해 해당 사용자의 토큰 계열을 모두 폐기한다.

# 모범답안
Access Token은 API 호출마다 전송되어 노출 가능성이 높으므로 수명을 5~15분 정도로 짧게 둔다. 만료되면 수명이 긴 Refresh Token으로 새 Access Token을 발급받는다. Refresh Token은 재발급 엔드포인트로만 전송되므로 노출 빈도가 낮고, 서버가 상태를 관리하기 쉽다.

Refresh Token 탈취에 대비해 첫째, 토큰(또는 해시)을 DB에 저장해 로그아웃·비밀번호 변경 시 폐기할 수 있게 한다. 둘째, 재발급 때마다 Refresh Token을 새로 발급하고 이전 토큰은 무효화하는 회전(rotation)을 적용한다. 이미 사용된 토큰이 다시 들어오면 탈취로 판단하고 해당 사용자의 토큰 계열 전체를 폐기해 재로그인을 요구한다. 셋째, 클라이언트에서는 HttpOnly·Secure·SameSite 쿠키에 보관해 XSS로 인한 탈취와 CSRF를 완화한다.
