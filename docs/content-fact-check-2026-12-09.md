# Task 12 Medium 7건 사실 확인 결과 (2026-12-09)

검증 방식: 1차 출처(IANA, RFC, Spring 공식 문서/Javadoc, OWASP, AWS 문서)를 WebFetch로 확인. 채점 로직 확인: `AnswerNormalizer`가 NFKC 정규화 + 소문자 변환 + 공백 전체 제거만 하고, `GradingService`는 정규화 후 **완전 일치**로 비교한다. 하이픈과 괄호는 제거하지 않는다.

| id | 판정 | 확인한 주장 | 출처와 내용 | 조치 |
|---|---|---|---|---|
| jwt-basic-005 | CORRECT (표현만 다듬음) | "`Authentication`이라는 표준 요청 헤더는 없다" | https://www.iana.org/assignments/http-fields/http-fields.xhtml — 등록된 필드 중 `Authentication`이라는 이름은 없다. 비슷한 이름은 `Authentication-Info`(RFC 9110 §11.6.3)와 `Authentication-Control`(RFC 8053 §4)뿐이고 둘 다 서버가 보내는 응답 헤더다. `Authorization`은 RFC 9110 §11.6.2에 정의되어 있다. | 해설 문구를 "`Authentication`이라는 이름의 표준 헤더는 없다(`Authentication-Info`처럼 이름이 비슷한 표준 헤더는 서버가 보내는 응답 헤더다)"로 수정 |
| jwt-inter-002 | NEEDS EDIT (정답 후보 보강) | 정답 후보 목록 / 일반 `Base64`는 오답 | RFC 4648 §5(URL·파일명에 안전한 문자 집합, `-` `_`), RFC 7515 §2(base64url, 패딩 생략). 해설의 사실 설명은 정확하다. 정규화 때문에 `Base64 URL`, `base64url`, `BASE64URL`, `Base 64 URL`, `베이스64 URL`은 이미 정답으로 처리된다. 일반 `Base64`는 어느 후보와도 완전 일치하지 않으므로 계속 오답이다. | 하이픈이나 띄어쓰기가 다른 표기가 빠져 있어 정답 후보 추가: `URL-safe Base64 인코딩`, `URL safe Base64 인코딩`, `Base64 URL safe`, `URL 안전 Base64`, `베이스64URL 인코딩`, `베이스64 URL-safe`, `URL-safe 베이스64` |
| jwt-inter-003 | NEEDS EDIT | "forward 등으로 같은 요청이 필터 체인을 다시 지나더라도 요청당 한 번만 실행" | https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/filter/OncePerRequestFilter.html — Javadoc은 "요청 디스패치(request dispatch)당 한 번 실행"을 목표로 한다고 설명한다. `doFilter`는 "이미 필터링됨" 요청 속성(필터 이름 + `.FILTERED`)이 있으면 필터 로직을 건너뛴다. `shouldNotFilterAsyncDispatch()`와 `shouldNotFilterErrorDispatch()`는 기본값이 `true`라서 ASYNC·ERROR 디스패치에서는 기본적으로 실행되지 않는다. 서버에 따라 REQUEST 안에 중첩되는 ERROR 디스패치는 `doFilterNestedErrorDispatch`로 따로 처리한다. FORWARD/INCLUDE는 Javadoc에 직접 언급되지 않는다. forward가 중복 실행되지 않는 이유는 위 속성 검사 동작 때문이다. | 해설을 "요청 디스패치당 한 번만 실행"으로 수정하고, `.FILTERED` 속성 때문에 forward 중 중복 실행되지 않는다는 점과 ASYNC·ERROR 기본 제외 및 해당 오버라이드 메서드를 추가 |
| jwt-adv-001 | CORRECT (설명 한 줄 추가) | Access Token 수명 "일반적으로 수 분~수십 분" / 회전 시 재사용이 감지되면 토큰 계열 전체 폐기 / 저장 위치 트레이드오프 | RFC 9700 §4.14: Refresh Token 덕분에 Access Token을 "짧은 수명"으로 발급할 수 있다고만 하고 수치는 없다. 무효화된 Refresh Token이 다시 들어오면 활성 Refresh Token을 폐기하고 재인가를 요구한다. 비밀번호 변경이나 로그아웃 시 폐기할 수 있다. 공개 클라이언트는 sender-constrained 토큰이나 회전이 필수다(§2.2.2). OWASP JWT Cheat Sheet(https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_Cheat_Sheet.html)도 "짧은 만료 시간"만 권하고 수치는 없다. "일반적으로"라는 단서가 있으므로 관행 표현으로 받아들일 만하다. "토큰 계열 전체 폐기"는 RFC의 "활성 Refresh Token 폐기"와 결과가 같은 업계 표현이다. | 해설에 "Access Token 수명에 표준으로 정해진 값은 없다(RFC 9700도 '짧은 수명'이라고만 한다)" 문장 추가. 루브릭은 변경 없음(합계 100) |
| svt-inter-002 | NEEDS EDIT (정답 후보 보강) | 정답 `Sticky Session`/`Session Affinity` | https://docs.aws.amazon.com/elasticloadbalancing/latest/application/sticky-sessions.html — AWS는 "sticky session(= session affinity)"라고 부른다. NGINX/F5 문서는 같은 기능을 "session persistence"라고 부른다(docs.f5.com 페이지는 인증서 오류로 이번에 다시 가져오지 못했고, 일반적으로 알려진 용어다). **'세션 고정'은 session fixation 공격과 겹치는 표현이라 정답에 넣지 않았다.** 해설에 이미 이 점을 구분하는 문장이 있다. | 정답 후보에 `Sticky-Session`, `Session Persistence`, `세션 퍼시스턴스` 추가. 해설에 "로드밸런서 제품에 따라 session persistence라고 부르기도 한다" 추가 |
| svt-inter-003 | NEEDS EDIT (정확도 보강) | "Spring Security는 기본적으로 세션 고정 보호가 켜져 있어 로그인 시 세션 ID를 변경" | https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html — 세션 고정 보호는 기본으로 켜져 있다. 기본 전략은 Servlet 3.1 이상에서 `changeSessionId`, 3.0 이하에서 `migrateSession`이다. 그 밖에 `newSession`과 `none`(권장하지 않음)이 있고, `sessionManagement(s -> s.sessionFixation(...))`로 설정한다. 원래 문장도 틀리지는 않았다. | 해설에 기본 전략 `changeSessionId`(Servlet 3.1+, `HttpServletRequest#changeSessionId()`)와 다른 전략(`migrateSession`·`newSession`)을 명시 |
| svt-adv-002 | NEEDS EDIT | "Access Token은 메모리, Refresh Token은 HttpOnly 쿠키" 절충안이 "많이 쓰인다" | IETF draft-ietf-oauth-browser-based-apps는 RFC 10017 "OAuth 2.0 for Browser-Based Applications"(BCP, 2026년 8월)로 발행되었다(https://www.rfc-editor.org/info/rfc10017, https://datatracker.ietf.org/doc/draft-ietf-oauth-browser-based-apps/). 권장 순서는 BFF > token-mediating backend > 브라우저 단독 클라이언트이며, 민감한 앱에는 BFF를 강하게 권장한다. 저장소 절(§8)은 악성 JS가 실행될 수 있으면 어떤 저장 방식도 토큰 탈취를 완전히 막지 못한다고 보고, 공격자가 새 인가 흐름으로 토큰을 새로 받을 수도 있다고 설명한다. "메모리 Access Token + HttpOnly 쿠키 Refresh Token" 구성을 권장 패턴으로 제시하지는 않는다. OWASP HTML5 Security Cheat Sheet는 localStorage에 세션 식별자를 저장하지 말라고 한다(XSS로 노출됨). | 모범답안의 "많이 쓰입니다"를 "실무에서 자주 보이는 절충안으로는 ... 구성이 있습니다"로 완화하고 BFF 대안을 추가. 해설에 RFC 10017의 입장(저장소로 XSS를 완전히 막을 수 없음, BFF 권장)을 추가. 루브릭 3번 항목을 "절충안 또는 BFF 같은 대안 제시"로 넓힘(가중치 20 유지, 합계 100) |

## 수정한 파일
- content/questions/auth/jwt/jwt-basic-005.md (해설 한 문장)
- content/questions/auth/jwt/jwt-inter-002.md (accepted 7개 추가)
- content/questions/auth/jwt/jwt-inter-003.md (해설)
- content/questions/auth/jwt/jwt-adv-001.md (해설 한 문장 추가)
- content/questions/auth/session-vs-token/svt-inter-002.md (accepted 3개 추가 + 해설)
- content/questions/auth/session-vs-token/svt-inter-003.md (해설)
- content/questions/auth/session-vs-token/svt-adv-002.md (루브릭 3번 문구, 해설, 모범답안)

front matter 형식, id, 객관식 정답 위치, 루브릭 가중치(합계 100)는 바꾸지 않았다. git add/commit과 Gradle 실행은 하지 않았다.

## 범위 밖 참고
- jwt-adv-002의 "`jti` 블랙리스트": 현재 OWASP JWT Cheat Sheet는 denylist 키로 `jti`와 `iss`를 함께 쓰라고 권장한다. 원시 JWT나 그 SHA-256 해시를 키로 쓰면 JWT malleability 때문에 우회될 수 있다고 경고한다. 선택적으로 "`jti`(+`iss`)"로 보강할 수 있다.
- 문항 내용이 바뀌었으므로 시드할 때 sha256 변경이 갱신으로 처리되는지 확인이 필요하다.
