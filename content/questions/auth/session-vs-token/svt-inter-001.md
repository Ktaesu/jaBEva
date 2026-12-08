---
id: svt-inter-001
keyword: session-vs-token
level: intermediate
type: short
accepted:
  - SameSite
  - Same-Site
  - SameSite 속성
  - SameSite attribute
---
# 문제
다른 사이트에서 시작된(cross-site) 요청에 쿠키를 함께 보낼지 여부를 `Strict`, `Lax`, `None` 값으로 제어해 CSRF 위험을 줄여 주는 쿠키 속성의 이름은?

# 해설
`SameSite` 속성은 cross-site 요청에 쿠키를 포함할지 제어한다. `Strict`는 cross-site 요청에 쿠키를 보내지 않고, `Lax`는 최상위 페이지 이동(링크 클릭 등) 같은 일부 안전한 요청에만 보내며, `None`은 항상 보낸다(`None`을 쓰려면 `Secure` 속성이 필요하다).
속성을 지정하지 않았을 때의 기본 동작은 브라우저마다 다를 수 있으므로, 중요한 쿠키는 명시적으로 지정하는 것이 좋다. SameSite만으로 모든 CSRF를 막을 수 있는 것은 아니어서 CSRF 토큰과 함께 쓰기도 한다.
