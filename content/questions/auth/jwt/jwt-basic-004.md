---
id: jwt-basic-004
keyword: jwt
level: basic
type: choice
choices:
  - id: a
    text: "Payload를 암호화해 내용을 숨긴다"
  - id: b
    text: "토큰 크기를 줄이기 위해 Header와 Payload를 압축한다"
  - id: c
    text: "사용자의 비밀번호 해시를 담아 로그인 시 비교한다"
  - id: d
    text: "Header와 Payload가 위변조되지 않았음을 검증한다"
correct: d
---
# 문제
JWT의 Signature 부분이 하는 역할로 가장 알맞은 것은?

# 해설
Signature는 Header와 Payload를 지정된 알고리즘과 키로 서명한 값이다. 서버는 받은 Header와 Payload로 서명을 다시 계산하거나(HS256 등) 공개키로 검증해(RS256 등) 결과가 일치하는지 확인하고, 일치하지 않으면 위변조된 토큰으로 보고 거부한다.
서명은 내용을 숨기지 않으므로 "Payload를 암호화한다"는 오답이다. 서명된 JWT의 Payload는 누구나 디코딩해 읽을 수 있다.
