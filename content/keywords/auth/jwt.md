---
id: jwt
category: auth
name: JWT
order: 1
---
JWT(JSON Web Token)는 당사자 간에 클레임(claim)을 JSON 형태로 간결하게 전달하기 위한 토큰 표준(RFC 7519)이다.
`Header.Payload.Signature` 세 부분을 각각 Base64URL로 인코딩해 점(`.`)으로 이어 붙인다.

- Header: 토큰 타입(`typ`)과 서명 알고리즘(`alg`)
- Payload: 클레임(`sub` 주체, `iat` 발급 시각, `exp` 만료 시각 등). 암호화가 아니라 인코딩일 뿐이므로 누구나 디코딩해 읽을 수 있다. 비밀번호 같은 민감 정보는 넣지 않는다.
- Signature: Header와 Payload를 비밀키(HS256 등 대칭키) 또는 개인키(RS256 등 비대칭키)로 서명한 값. 내용이 위변조되지 않았는지 검증하는 데 사용한다.

클라이언트는 보통 `Authorization: Bearer <토큰>` 헤더로 토큰을 보내고, 서버는 세션 저장소 없이 서명과 만료 시각만 확인해 인증할 수 있다(stateless).
대신 한 번 발급한 토큰을 만료 전에 무효화하기 어렵기 때문에, 짧은 수명의 Access Token과 서버가 관리하는 Refresh Token을 함께 쓰는 설계가 흔하다.
