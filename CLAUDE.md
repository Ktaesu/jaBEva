# jaBEva 작업 규칙

Claude Code가 이 저장소에서 작업할 때 항상 따른다.

## PR 병합 전 CodeRabbit 리뷰 (필수)

코드·콘텐츠 작업을 하고 병합하라는 지시를 받으면 **무조건** 이 순서로 한다.

1. PR을 열자마자 `@coderabbitai review`를 PR 코멘트로 남긴다. 이 저장소는 별이 10개 미만이라 자동 리뷰가 꺼져 있고(체크가 SKIPPED), 병합한 뒤에 요청하면 응답이 오지 않으므로 반드시 병합 전에 요청한다.
2. 리뷰(코멘트·리뷰·인라인 코멘트)가 올 때까지 확인하고 내용을 읽는다. 지적 사항은 고치거나 사용자에게 보고한다.
3. 그다음 사용자 지시에 따라 `gh pr merge --merge`로 병합한다.

몇 분이 지나도 리뷰가 오지 않으면 조용히 병합하지 말고 사용자에게 알린다.

## 브랜치와 병합

- 흐름은 main(배포) ← dev(통합) ← 작업 브랜치. 작업 브랜치는 `origin/dev`에서 새로 따고 PR은 dev 대상이다.
- 병합은 사용자의 명시적 지시가 있을 때만 한다.
- 커밋 말미에 `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, PR 본문 끝에 `🤖 Generated with [Claude Code](https://claude.com/claude-code)`.

## 비밀과 운영 호출

- API 키, 엣지 시크릿, admin 토큰 값을 저장소·문서·로그·채팅에 남기지 않는다. 값은 사용자가 직접 입력한다. 비밀 환경변수에 `NEXT_PUBLIC_` 접두사를 붙이지 않는다.
- 운영(Render/Vercel)을 호출해 무료 Gemini 한도를 쓰는 작업은 실행 직전에 사용자에게 먼저 묻는다. 한도를 쓰지 않는 읽기 조회(`/api/categories`, `grading-stats`)는 묻지 않아도 된다.

## 환경

- Windows. `python -`(stdin 실행)은 셸이 멈추므로 쓰지 않는다. 일부 파일은 CRLF이므로 Edit 도구로 고치거나 줄바꿈을 보존한다.
