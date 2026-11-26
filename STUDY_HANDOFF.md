# 골목지도 · 새 Codex 채팅 이어가기

이 파일을 집에서 새 Codex 채팅에 첨부하고 아래 문장을 보내면 된다.

> 이 파일은 이전 채팅의 학습 인수인계야. 프로젝트 코드와 학습 기록을 확인하고, **사진을 고를 때는 미리보기만 뜨고 저장을 눌렀을 때만 파일이 생기는지 확인하는 실습부터** 이어가 줘. 프로젝트 코드는 내가 직접 작성할게.

## 내가 원하는 학습 방식

- 코드를 보면 대략 읽을 수 있고, 빈 파일에서 혼자 구현할 때는 단계별 연습이 필요하다. Java 21 기본부터 심화까지 교재처럼 배우면서 Spring MVC, Thymeleaf, MySQL로 맛집 지도에 적용하고 싶다.
- **개념 설명 → 작은 예제 → 내가 푸는 연습 문제 → 코드와 설명 리뷰 → 이해가 확인되면 프로젝트 적용 과제** 순서로 진행한다. 한 번에 현재 과제에 필요한 개념을 다룬다.
- 새 개념을 설명하기 전에 `LEARNING_LOG.md`를 참고한다. 예제에서 새 자바 문법이나 타입이 나오면 설명과 짧은 예제, 이해도 확인 질문을 붙인다.
- 구현은 내가 한다. 막혀서 힌트를 요청하면 막힌 부분을 좁힌 작은 힌트부터 준다. 내가 코드 확인을 요청할 때는 평소에 실행을 마친 상태이므로 소스 중심으로 리뷰한다. 오류가 있다고 하면 해당 흐름부터 확인한다.
- [러닝로그](LEARNING_LOG.md)는 전체 진도와 다음 방향을 기록한다. 질문, 오답, 예제, 이해도와 보완점은 날짜별 로그에 자세히 적는다. [프로젝트 계획](PROJECT_PLAN.md)은 본 프로젝트의 화면과 구현 순서다.
- 코드 리뷰를 요청할 때마다 별도 요청 없이 러닝로그와 해당 날짜 로그를 함께 갱신한다.

## 프로젝트와 집에서 열기

가칭 **골목지도**는 내가 등록한 맛집의 공개 지도다. 탐색, 맛집 상세, 후기, 댓글, 후기 좋아요, 주간 조회수 상위 최대 5곳을 목표로 한다. 순위 집계 기간은 한국 시간 월요일 00:00부터 다음 월요일 00:00 직전까지로 정했다.

1. 집 PC에 같은 프로젝트 소스와 이 파일을 가져온다. Git으로 옮긴다면 현재 코드와 문서가 들어 있는 커밋을 사용한다. 이 파일에는 소스 자체가 포함되어 있지 않다.
2. IntelliJ에서 `build.gradle`이 있는 폴더를 열고 JDK 21을 지정한다. 현재 학습 앱은 Spring MVC, Thymeleaf, JdbcTemplate과 로컬 MySQL을 사용한다. `application.yaml`의 스키마인 `alley_map_practice`를 준비하고 실행 환경에 `MYSQL_USERNAME`과 `MYSQL_PASSWORD`를 지정한다.
3. `TestApplication.main()`을 실행한다. PowerShell이 JDK를 잡고 있다면 프로젝트 루트에서 `./gradlew.bat bootRun`도 가능하다. `Started TestApplication`을 확인하고 `http://localhost:8081/restaurants`에 접속한다.
4. 콘솔 한글이 깨지면 IntelliJ의 콘솔 기본 인코딩이 UTF-8인지 확인한다. 이전 PC에서는 Gradle 설정의 빌드 및 실행을 IntelliJ IDEA로 바꾼 뒤 콘솔 한글을 정상 출력했다. 테스트 실행 설정은 일반 `main()` 실행과 별개다.

## 지금까지 배운 내용

- 자바 기초에서는 자료형, 형 변환과 정수 나눗셈, 비교와 논리 연산, `if`와 반복문, 배열, 매개변수와 반환값을 배웠다. `99`와 `100`처럼 경계값 앞뒤를 실행하는 습관을 연습했다.
- 객체지향에서는 생성자, `this`, 참조 복사, `private`, getter, 인스턴스 메서드, 객체 간 참조, `extends`, `implements`, `super`, 오버라이딩, 다형성, `null`, `throw`와 `try`/`catch`를 다뤘다. 부모 타입으로 호출할 수 있는 메서드를 판단하고, 실행되는 오버라이딩 구현은 실제 객체가 정한다.
- 컬렉션에서는 `List`/`ArrayList`, `Map`/`HashMap`, `Set`/`HashSet`, 제네릭, `Integer`와 오토박싱, `equals()`와 `hashCode()`를 연습했다. `getOrDefault()`는 기본값으로 조회하며 `put()`이 맵을 변경한다.
- 람다와 스트림에서는 `filter`, `map`, `sorted`, `limit`, `toList`와 `Optional`의 `findFirst` 결과, `map`, `orElse`를 다뤘다. `List.sort()`는 원본 순서를 바꾸고 `stream().sorted()`는 정렬된 순서로 요소를 전달한다. `LocalDate`로 주간 범위의 두 경계를 확인했다.
- 웹에서는 `@Controller`와 `@RestController`, 요청 경로와 뷰 이름, `Model`, `th:each`, `th:text`, `th:href`, `@PathVariable`, 안내 화면과 HTTP 404, 폼의 GET/POST, `th:action`, 입력 `name`과 `@RequestParam`의 연결을 실습했다.

## 코드에서 어디부터 볼지

| 파일 또는 화면 | 현재 역할 |
| --- | --- |
| `src/main/java/com/example/test/VariablePractice.java` | 자바 콘솔 실습을 모아 둔 곳 |
| `src/main/java/com/example/test/WelcomeController.java` | 메뉴·책 상세, 책 감상 폼, 사진 업로드 등 독립 연습 |
| `src/main/java/com/example/test/controller/RestaurantController.java` | 맛집 목록과 상세 조회, 후기 폼 GET/POST |
| `src/main/java/com/example/test/domain/Restaurant.java` | 맛집 객체, 이름·평점 등 필드와 동작 |
| `src/main/resources/templates/` | 목록, 상세, 404 안내, 후기 폼 HTML |

- `/restaurants`는 MySQL 목록을 페이징하고 최신순·인기순으로 정렬한다. 검색 결과에서 검색어, 정렬값, 페이지 번호가 유지되는 것을 확인했다. 주간 랭킹은 조회 기록에서 상위 세 곳을 집계한다.
- 맛집 상세는 DB에 누적 조회수와 조회 기록을 저장하고, 후기 목록과 평균을 표시한다. `/photo-practice`는 별도 연습 폼으로, 브라우저 미리보기와 로컬 저장을 실습한다.

## 다음 채팅에서 시작할 지점

1. **사진 연습 확인** · `/photo-practice`에서 선택만 했을 때는 미리보기만 뜨고, 저장하면 `uploads`에 파일 한 개가 생기는지 본다. 그 뒤 새로고침해도 추가 파일이 없어야 한다.
2. **맛집 등록에 적용** · 상호명과 사진을 함께 받고, 파일의 저장 이름을 DB에 맛집과 연결한다. 이어서 상세 화면에서 사진을 보여준다.
3. **이후 계획** · 회원가입 → 로그인·로그아웃과 내 글 권한 → 회원 탈퇴 순서로 연습한다. 자세한 질문과 예제는 [11월 26일 로그](261126.md)에서 복습한다.
