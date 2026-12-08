---
id: jwt
category: auth
name: JWT
order: 1
---
JWT(JSON Web Token)는 당사자 간에 클레임을 JSON으로 안전하게 전달하기 위한 토큰 표준(RFC 7519)이다.
`Header.Payload.Signature` 세 부분을 각각 Base64URL로 인코딩해 점(`.`)으로 이어 붙인다.

- Header: 토큰 타입과 서명 알고리즘(`alg`)
- Payload: 클레임(`sub`, `exp`, `iat` 등). 암호화가 아니라 인코딩일 뿐이므로 누구나 읽을 수 있다.
- Signature: Header와 Payload를 비밀키(HS256) 또는 개인키(RS256)로 서명한 값. 위변조 검증에 사용한다.

서버가 세션 상태를 저장하지 않고도 인증 정보를 검증할 수 있지만, 한 번 발급한 토큰을 만료 전에 무효화하기 어렵다는 단점이 있다.
