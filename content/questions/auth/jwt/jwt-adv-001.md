---
id: jwt-adv-001
keyword: jwt
level: advanced
type: essay
rubric:
  - point: "Access Token은 수명을 짧게, Refresh Token은 길게 두어 탈취 피해 범위를 줄인다는 분리 이유를 설명한다"
    weight: 30
  - point: "Refresh Token을 서버 측(DB 등)에 저장해 폐기(revoke)할 수 있게 하는 방안을 설명한다"
    weight: 25
  - point: "Refresh Token 회전(rotation)과 이미 사용된 토큰 재사용 감지 시 토큰 계열 전체를 폐기하는 방식을 설명한다"
    weight: 25
  - point: "클라이언트 저장 위치(HttpOnly·Secure 쿠키 등)와 XSS/CSRF 같은 보안 고려사항을 언급한다"
    weight: 20
---
# 문제
JWT 기반 인증에서 Access Token과 Refresh Token을 분리해 사용하는 이유는 무엇인가요? 또 Refresh Token이 탈취되는 상황에 대비한 설계 방안을 설명해 주세요.

# 해설
JWT는 서버가 상태를 저장하지 않고 검증하므로 만료 전에 무효화하기 어렵다. 그래서 Access Token의 수명을 짧게 유지하고, 새 Access Token 발급에만 쓰이는 Refresh Token을 별도로 둔다. Access Token 수명에 표준으로 정해진 값은 없으며(OAuth 2.0 보안 BCP인 RFC 9700도 "짧은 수명"이라고만 한다), 서비스의 위험도와 사용성을 고려해 정한다.
Refresh Token은 서버에 저장·관리해 폐기할 수 있어야 하며, 사용할 때마다 새 Refresh Token으로 교체(rotation)하고 이미 사용된 토큰이 다시 제출되면 탈취로 간주해 해당 토큰 계열을 모두 폐기한다.
클라이언트 측 저장 위치는 정답이 하나로 정해져 있지 않다. HttpOnly 쿠키는 XSS로 인한 토큰 탈취를 줄이지만 CSRF 대책이 필요하고, 메모리·Web Storage는 CSRF에는 강하지만 XSS에 노출된다는 트레이드오프를 설명할 수 있으면 된다.

# 모범답안
Access Token은 API 호출마다 전송되어 노출 가능성이 높으므로 일반적으로 수 분~수십 분 정도로 수명을 짧게 둡니다. 만료되면 수명이 긴 Refresh Token으로 새 Access Token을 발급받습니다. Refresh Token은 재발급 엔드포인트로만 전송되므로 노출 빈도가 낮고, 서버가 상태를 관리하기도 쉽습니다.

Refresh Token 탈취에 대비해 첫째, 토큰(또는 그 해시)을 DB나 Redis에 저장해 로그아웃·비밀번호 변경 시 폐기할 수 있게 합니다. 둘째, 재발급 때마다 Refresh Token을 새로 발급하고 이전 토큰은 무효화하는 회전(rotation)을 적용합니다. 이미 사용된 토큰이 다시 들어오면 탈취로 판단하고 해당 토큰 계열 전체를 폐기해 재로그인을 요구합니다. 셋째, 클라이언트에서는 Refresh Token을 HttpOnly·Secure·SameSite 속성을 준 쿠키에 보관해 JavaScript로 읽히지 않게 하고, 쿠키 자동 전송으로 생기는 CSRF는 SameSite 설정이나 CSRF 토큰으로 완화합니다.
