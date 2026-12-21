---
id: ioc-inter-003
keyword: ioc-di
level: intermediate
type: short
accepted:
  - singleton
  - 싱글톤
  - 싱글턴
  - "\"singleton\""
  - singleton스코프
  - 싱글톤스코프
  - singletonscope
  - 싱글턴스코프
  - 싱글톤(singleton)
  - singleton(싱글톤)
  - singleton(기본)
---
# 문제
스프링 빈에 스코프를 따로 지정하지 않았을 때 적용되는 기본 스코프의 이름은? (영어 또는 한글 한 단어로 쓰세요)

# 해설
스프링 빈의 기본 스코프는 `singleton`이며, 컨테이너당 해당 빈 정의마다 인스턴스를 하나만 만들어 공유한다. 주입하거나 조회할 때마다 새 인스턴스가 필요하면 `prototype`을 지정한다.
다만 싱글톤 빈에 프로토타입 빈을 직접 주입하면 주입은 싱글톤 생성 시점에 한 번만 일어나므로, 이후에도 같은 프로토타입 인스턴스를 계속 쓰게 된다는 점을 주의해야 한다(`ObjectProvider`나 스코프드 프록시를 쓰면 다르다).
