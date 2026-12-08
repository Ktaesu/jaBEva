---
id: svt-adv-002
keyword: session-vs-token
level: advanced
type: essay
rubric:
  - point: "localStorage·sessionStorage에 저장하면 CSRF 위험은 낮지만, XSS가 발생하면 스크립트가 토큰을 읽어 탈취할 수 있다는 점을 설명한다"
    weight: 30
  - point: "HttpOnly 쿠키에 저장하면 JavaScript로 읽을 수 없어 탈취 위험이 줄지만, 브라우저가 자동 전송하므로 SameSite 속성이나 CSRF 토큰 등 CSRF 대책이 필요하다는 점을 설명한다"
    weight: 30
  - point: "Access Token은 메모리에, Refresh Token은 HttpOnly·Secure 쿠키에 두는 절충안이나, 토큰을 서버(BFF)가 보관하고 브라우저에는 HttpOnly 세션 쿠키만 두는 방식 같은 대안을 제시한다"
    weight: 20
  - point: "정답이 하나로 정해진 문제가 아니며, 어떤 저장 방식이든 XSS 자체를 막는 것(출력 이스케이프, CSP 등)이 우선이라는 점을 언급한다"
    weight: 20
---
# 문제
SPA(React 등)와 Spring 백엔드 API로 구성된 서비스에서 브라우저가 인증 토큰을 어디에 저장해야 할지 고민하고 있습니다. localStorage와 HttpOnly 쿠키의 트레이드오프를 설명해 주세요.

# 해설
이 질문은 실무에서도 의견이 갈리는 주제라 "무조건 X"라고 답하기보다 위협 모델별 트레이드오프를 설명하는 것이 중요하다.
localStorage는 JavaScript로 언제든 읽을 수 있어 XSS가 발생하면 토큰이 그대로 탈취될 수 있다. 대신 브라우저가 자동으로 붙여 보내지 않으므로 CSRF 위험은 낮다. HttpOnly 쿠키는 스크립트가 값을 읽을 수 없지만 자동 전송되므로 CSRF 대책이 필요하다. 또 HttpOnly 쿠키라도 XSS가 있으면 공격자가 피해자 브라우저에서 요청을 보내게 할 수는 있으므로, XSS 방어 자체가 가장 중요하다.
참고로 IETF의 브라우저 기반 앱 OAuth 가이드(RFC 10017, OAuth 2.0 for Browser-Based Applications)는 어떤 브라우저 저장소도 XSS가 있을 때 토큰 탈취를 완전히 막지 못한다고 보고, 민감한 서비스에는 토큰을 백엔드(BFF)가 보관하고 브라우저에는 HttpOnly 세션 쿠키만 주는 구조를 가장 강하게 권장한다.

# 모범답안
localStorage에 토큰을 두면 구현이 간단하고 브라우저가 자동으로 전송하지 않아 CSRF 위험은 낮지만, JavaScript로 언제든 읽을 수 있기 때문에 XSS 취약점이 하나라도 있으면 토큰이 외부로 탈취될 수 있습니다.

HttpOnly 쿠키에 두면 스크립트로 값을 읽을 수 없어 토큰 자체가 유출될 위험은 줄어듭니다. 대신 브라우저가 요청마다 자동으로 쿠키를 붙이므로 CSRF에 대비해 SameSite 속성을 설정하거나 CSRF 토큰을 함께 사용해야 하고, HTTPS에서만 전송되도록 Secure 속성도 지정합니다.

실무에서 자주 보이는 절충안으로는 수명이 짧은 Access Token은 JavaScript 메모리에만 두고, Refresh Token은 HttpOnly·Secure·SameSite 쿠키에 담아 재발급 요청에만 쓰는 구성이 있습니다. 보안 요구가 높다면 토큰을 아예 백엔드(BFF, Backend for Frontend)가 보관하고 브라우저에는 HttpOnly 세션 쿠키만 주는 방식도 고려합니다. 다만 이 문제에 정답은 하나가 아니며, 어떤 방식을 쓰든 XSS가 있으면 공격자가 사용자 권한으로 요청을 보낼 수 있으므로 출력 이스케이프와 CSP 같은 XSS 방어를 먼저 갖추는 것이 가장 중요합니다.
