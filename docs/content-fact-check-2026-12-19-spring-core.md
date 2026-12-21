# Spring 핵심 콘텐츠 사실 검수 (2026-12-19)

기준 버전: Spring Boot 4.2.0, Spring Framework 7.1.0(참조 문서는 7.1.1 페이지, Javadoc은 7.1.0·7.1.1 혼재), JDK 25. 패키지는 `jakarta.*`.
1차 출처: Spring Framework 참조 문서와 Javadoc, Spring Boot 참조 문서와 API 문서(docs.spring.io), 일부는 v7.1.1 태그 소스.
방법: 키워드별 하위 에이전트가 판정(초안 작성 에이전트와 검수 에이전트는 별개). 고친 문장은 별도 에이전트가 한 번 더 확인했고, 그 결과로 `@Priority` 서술을 다시 고쳤다.

## 검토 때 확인해 주세요 (검수 한계)
- **`@Qualifier`와 `@Primary`의 상호 우선순위**는 참조 문서에 명시가 없다. "`@Qualifier`가 후보를 먼저 좁힌다"는 한정자의 narrowing 설명과 구현(`DefaultListableBeanFactory`)에서 추론했다. 이름 매칭은 참조 문서가 "다른 해소 수단이 없을 때"라고 쓴다.
- **`@Priority`**: v7.1.1 소스에서는 `@Primary` 다음 이름 매칭, 그다음 `@Priority` 순이라 초안의 "`@Primary`(또는 `@Priority`) 후 이름 매칭"이 틀렸다. 문서가 순서를 명시하지 않으므로 콘텐츠에서 `@Priority`를 아예 뺐다(소스는 요약기를 거쳐 읽었다).
- **`@PostConstruct`가 `postProcessBeforeInitialization` 안에서 실행된다**는 문장은 Javadoc에 직접 없고 v7.1.1 소스(`InitDestroyAnnotationBeanPostProcessor`)로 확인했다. 실행 순서(`@PostConstruct` → `afterPropertiesSet` → init 메서드)는 참조 문서에 명시돼 있다.
- "Spring 4.3부터" 단일 생성자 암묵 주입: 동작은 7.1.1 문서에서 확인했지만 4.3이라는 버전 표기는 현재 문서에 없다(4.3 릴리스 노트 사항).
- 생성자 주입의 "테스트하기 쉽다"와 필드 주입의 단점은 공식 문서의 명시가 아니라 업계 통념이다.
- `spring.aop.proxy-target-class` 기본값 `true`는 Boot 4.2.0 속성 부록에서 확인했다(참조 문서 본문은 "기본 CGLIB"로만 적는다).
- `@Lazy`가 순환 참조를 푼다는 직접 서술은 문서에 없어 "지연 해소 프록시를 주입해 우회할 수 있다"로 약하게 썼다.

## ioc-di
| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 | NEEDS EDIT | 후보 선택 순서 | autowired-primary·autowired-qualifiers(7.1.1), `DefaultListableBeanFactory` | 순서를 한정자 → `@Primary` → 이름 일치 → 예외로 고침. 재검수에서 `@Priority`를 순서에서 제거 |
| 개념 요약 | CORRECT | IoC·DI 정의, 생성자 주입 권장, 단일 생성자, `ApplicationContext`, 스코프 | introduction, factory-collaborators, autowired, factory-scopes | 없음. 순환 참조 문장에 "Framework 기본은 허용, 생성자 순환은 일반적으로 실패(`@Lazy`로 우회 가능)" 추가 |
| ioc-basic-001~003 | CORRECT | 정답과 오답 | introduction, factory-collaborators, `ApplicationContext` Javadoc | 없음 |
| ioc-basic-004 | NEEDS EDIT (경미) | 생성자가 여럿일 때 | autowired.html | "`@Autowired`로 지정, 없으면 기본 생성자"로 정밀화(재검수 CORRECT) |
| ioc-basic-005 | NEEDS EDIT (경미) | `NoUniqueBeanDefinitionException` 조건 | autowired-primary, autowired-qualifiers | 해설 문구 교체 |
| ioc-inter-001 | NEEDS EDIT (경미) | `@Qualifier`가 후보를 좁힌다는 서술 | autowired-qualifiers | 해설 문구 교체 |
| ioc-inter-002 | NEEDS EDIT (경미) | accepted 범위, Boot 속성이라는 한정 | `SpringApplication` API 4.2.0 | `=true` 변형 2개 추가, 해설에 Boot 속성임을 덧붙임 |
| ioc-inter-003 | NEEDS EDIT | "요청마다"가 request 스코프와 혼동됨, accepted 범위 | factory-scopes | "주입하거나 조회할 때마다"로 교체, 변형 5개 추가 |
| ioc-adv-001 | CORRECT | 주입 방식 비교, 생성자 순환 실패 | factory-collaborators | 없음 |
| ioc-adv-002 | NEEDS EDIT | 후보 선택 순서, `@Lazy` 우회 | 위와 같음, `Lazy` Javadoc | 순서 정밀화(`-parameters` 명시), `@Priority` 제거, `@Lazy`는 "지연 해소 프록시"로 약화 |

## aop
| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 | CORRECT | 용어, 프록시 기반 런타임 위빙, 메서드 실행 지점만, 자기 호출, Boot 기본 CGLIB | introduction-defn, introduction-spring-defn, proxying, Boot aop.html 4.2.0 | 없음 |
| aop-basic-001 | CORRECT | 정답 b(런타임 프록시) | introduction-defn | 해설에 "Boot는 기본 CGLIB" 추가 |
| aop-basic-002~005 | CORRECT | `@Around`, 자기 호출, 필드·생성자는 AspectJ, `proxyTargetClass` 기본값 | advice, proxying, `EnableAspectJAutoProxy` Javadoc 7.1.0 | 없음 |
| aop-inter-001~003 | CORRECT | `@Aspect`, `ProceedingJoinPoint`, `spring.aop.proxy-target-class` | at-aspectj, advice, Boot 속성 부록 4.2.0 | 없음 |
| aop-adv-001 | CORRECT | 자기 호출 원인과 해결책 | proxying(7.1.1), `AopContext` Javadoc | 없음 |
| aop-adv-002 | NEEDS EDIT (경미) | 모범답안 끝 문장의 Boot 기본값 이유 | Boot aop.html | 이유 단정을 약화(재검수 CORRECT) |

## bean-lifecycle
| id | 판정 | 주장 | 출처 | 조치 |
|---|---|---|---|---|
| 개념 요약 | NEEDS EDIT | 초기화 순서 표기 | factory-nature(7.1.1), `BeanFactory` Javadoc, `InitDestroyAnnotationBeanPostProcessor` 소스 | `@PostConstruct`를 `postProcessBeforeInitialization` 단계 안에 표기(재검수 CORRECT) |
| 개념 요약 | CORRECT | 소멸 순서, `destroyMethod` 추론, `jakarta.annotation`, 싱글톤 eager와 `@Lazy`, 셧다운 훅 | factory-nature, `Bean`·`Lazy` Javadoc, Boot spring-application 4.2.0 | 없음 |
| bean-basic-001~003 | CORRECT | 순서, 프로토타입 소멸 콜백 미호출, 추론 대상 메서드 | factory-nature, factory-scopes, `Bean` Javadoc | 없음 |
| bean-basic-004 | NEEDS EDIT | "AOP 프록시도 이 단계에서"는 절대 표현, 오답 d가 하위 인터페이스 때문에 100% 틀리지 않음 | `BeanPostProcessor`·`InstantiationAwareBeanPostProcessor` Javadoc | b를 "보통 초기화 이후"로, d를 "일반적인 `BeanPostProcessor`"로 한정(재검수 CORRECT) |
| bean-basic-005 | NEEDS EDIT | 해설의 느슨한 문장 | `Lazy` Javadoc | 해설과 오답 d 문구 교체 |
| bean-inter-001~003 | CORRECT | 정답과 accepted | `CommonAnnotationBeanPostProcessor`, `InitializingBean`, `BeanPostProcessor` Javadoc | 없음 |
| bean-adv-001 | NEEDS EDIT | `@PostConstruct`의 위치 | 위와 같음 | 해설·모범답안 교체(재검수 CORRECT) |
| bean-adv-002 | NEEDS EDIT | `@Lookup` 제약, 스코프드 프록시 | factory-method-injection, factory-scopes(7.1.1) | `@Lookup` 제약과 프록시 주의 추가(재검수 CORRECT) |

## 안 고친 선택 보강
- bean-basic-003 해설에 "`destroyMethod` 추론은 `@Bean` 메서드 기준" 추가, bean-inter-003 해설의 `BeanFactoryPostProcessor` 문구 정밀화, aop-adv-001 루브릭 4번의 자기 주입 단점 표현은 검수자가 경미한 선택 사항으로 표시해 반영하지 않았다.

## CodeRabbit 리뷰 반영 (PR #25, 인라인 8건 모두 Minor)
| 파일 | 지적 | 조치 |
|---|---|---|
| bean-lifecycle 요약, bean-basic-003 | `DisposableBean` 구현 빈은 `close`/`shutdown` 추론에서 제외됨 | 요약에 예외 추가, basic-003 문제를 "`DisposableBean` 미구현 일반 싱글톤"으로 한정하고 해설에 예외 추가 |
| ioc-di 요약, ioc-adv-002 | `@Priority` 단독 후보는 예외 없이 선택될 수 있어 예외 조건이 절대적이지 않음 | 예외 문구를 "`@Priority` 같은 다른 기준으로도 정해지지 않으면"으로 한정(순서 서술에는 여전히 `@Priority`를 넣지 않음) |
| aop-inter-003, ioc-inter-002 | 문제는 접두사 포함 이름을 요구하는데 접두사 없는 답이 정답 처리됨 | 접두사 없는 허용 답안 제거 |
| bean-adv-001, bean-lifecycle 요약 | `BeanNameAware` 등은 직접 호출, `ApplicationContextAware` 등은 `ApplicationContextAwareProcessor`가 `postProcessBeforeInitialization`에서 호출 | 요약·해설·모범답안에 구분 추가 |
| bean-adv-001 | 소멸 콜백은 싱글톤 기준이고 프로토타입은 호출되지 않음 | 루브릭·해설·모범답안에 "싱글톤" 한정과 프로토타입 예외 추가 |
| bean-adv-002 | `ObjectProvider`는 `getObject()`, `jakarta.inject.Provider`는 `get()` | 모범답안에 두 메서드 구분 |

## CodeRabbit 2차 리뷰 반영 (배포 PR #26, 13건 모두 Minor)
| 파일 | 지적 | 조치 |
|---|---|---|
| aop-adv-001, aop-basic-001 | "모든 Advice를 실행한 뒤 대상에 위임"은 `@Around`(대상 호출 생략 가능), `@After`(대상 종료 후)와 맞지 않음 | "Advice를 적용하며 대상 객체에 호출을 위임"으로 교체 |
| aop-adv-001 | 루브릭이 별도 빈 분리와 대안 둘 이상을 요구해 유효한 해결책 하나만 쓴 답이 감점됨 | 루브릭을 "유효한 해결책 하나 이상", "그 밖의 해결책 하나 이상"으로 완화 |
| aop-inter-001 | `@` 포함 여부 무관이라면서 `@어스펙트`, `@에스펙트`가 없음 | 허용 답안 2개 추가 |
| aop-inter-003 | `proxyTargetClass=true`를 강제하는 다른 설정이 있으면 `false`여도 클래스 프록시 | 해설에 단서 추가 |
| bean-adv-001, bean-lifecycle 요약 | 루브릭·요약의 Aware 위치가 `ApplicationContextAware`와 맞지 않음, 모범답안·루브릭에 `DisposableBean` 예외 없음 | 루브릭·요약·모범답안 수정 |
| bean-basic-001 | 같은 메서드를 `@PostConstruct`와 `initMethod`로 지정하면 한 번만 호출됨 | 문제에 "서로 다른 메서드" 조건, 해설에 예외 추가 |
| bean-inter-003 | 후처리기가 `getBean()`을 호출하면 빈이 일찍 만들어질 수 있음, "모든 빈 인스턴스" 단정 | 문제를 "일반 빈"으로, 해설에 단서 추가 |
| ioc-basic-004 | record 등은 canonical 생성자 때문에 결과가 다를 수 있음 | "일반 클래스" 한정과 단서 추가 |
| ioc-basic-005 | 컬렉션 주입은 `@Primary`와 무관하게 모두 주입됨 | 문제를 단일 값 주입으로 한정, 해설에 컬렉션 예외 추가 |
| ioc-inter-002, ioc-di 요약, 이 문서 | `@Lazy`로 생성자 순환을 우회할 수 있음 | "일반적인 생성자 순환은 실패(`@Lazy`로 우회 가능)"로 한정 |
| ioc-inter-003, ioc-di 요약 | 스코프드 프록시·`ObjectProvider`를 쓰면 프로토타입 주입 서술이 달라짐 | "직접 주입하면"으로 한정 |

이 PR은 사용자 지시("전부 고침, 리뷰 없이 병합")에 따라 CodeRabbit 재리뷰 없이 병합한다(리뷰 한도 소진). 1·2차 리뷰의 지적은 모두 반영했다.
