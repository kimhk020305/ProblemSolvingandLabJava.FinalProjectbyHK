# ProblemSolvingandLabJava.FinalProjectbyHK
세종대학교 문제해결및실습:JAVA 과제 제출
25012313 김하경

# 책 리뷰 & 인상 깊은 문장 아카이브 (Book & Quote Archive)

독서 후 느낀 한줄평과 책 속에서 발견한 인상 깊은 문장을 저장·검색·회고할 수 있는 Java Swing 기반 프로그램입니다.

---

## 1. 문제 정의 및 목표
- **문제 배경:** 책을 읽고 난 뒤 좋았던 문장을 사진이나 메모장에 흩어두면 다시 찾기 어렵고, 어떤 책의 몇 페이지에 있던 구절인지 잊어버리는 경우가 많습니다.
- **개발 목표:** 책 정보와 리뷰를 관리하면서 책별 인상 깊은 문장을 페이지·태그·메모와 함께 구조화해 저장하고, 키워드 검색·랜덤 추천·독서 통계 시각화를 통해 지속적인 독서 회고를 돕는 프로그램을 구현합니다.

---

## 2. 주요 기능
1. **책 관리 (CRUD):** 도서 등록(제목, 저자, 장르, 1~5점 평점, 한줄평), 목록 조회, 수정, 삭제 (책 삭제 시 하위 문장 자동 삭제)
2. **인상 깊은 문장 관리 (CRUD):** 특정 책에 문장, 페이지 번호, 태그, 내 생각(메모) 등록·조회·수정·삭제 및 페이지 오름차순 자동 정렬
3. **태그 필터링 및 키워드 검색:** `HashSet`으로 수집된 태그 콤보박스 필터링 및 전체 문장·메모 대상 키워드 검색
4. **오늘의 문장 추천:** 저장된 문장 중 1건을 무작위로 뽑아 출처(책 제목·저자·페이지) 및 메모와 함께 팝업으로 출력
5. **독서 통계 및 시각화:** 총 도서 수, 총 문장 수, 평균 평점, 최다 문장 등록 도서 집계 및 `paintComponent(Graphics g)` 기반 장르별 독서량 막대그래프 출력
6. **파일 입출력(자동 저장/불러오기):** `books.txt`, `quotes.txt`에 UTF-8 텍스트 형식으로 저장 및 실행 시 자동 로드 (메뉴바 수동 저장·불러오기 지원)

---

## 3. 프로그램 구조
데이터 모델, 비즈니스 로직, 파일 입출력, GUI 계층을 총 8개의 클래스로 분리했습니다.

| 구분 | 클래스명 | 주요 역할 |
| :--- | :--- | :--- |
| **데이터 모델** | `Book` | 도서 1권의 정보 캡슐화 (`private` 필드, 생성자, Getter/Setter, 별점 문자열 변환) |
| **데이터 모델** | `Quote` | 인상 깊은 문장 1건의 정보 캡슐화 (`bookId`로 도서와 연결) |
| **핵심 로직** | `ArchiveManager` | `ArrayList`, `HashMap`, `HashSet`을 활용한 CRUD, 검색, 정렬, 랜덤 추천, 통계 계산 |
| **파일 입출력** | `FileManager` | `BufferedReader`/`BufferedWriter` 기반 파일 저장·불러오기 및 구분자(`\|`)·줄바꿈 이스케이프 처리 |
| **GUI (메인)** | `MainFrame` | `JFrame` 상속 메인 창, 메뉴바, 2단 분할 레이아웃(`JSplitPane`), 이벤트 처리 및 `main()` 진입점 |
| **GUI (입력)** | `BookDialog` | 도서 등록·수정용 모달 `JDialog` (`JComboBox`, `JSlider`, 입력 검증) |
| **GUI (입력)** | `QuoteDialog` | 문장 등록·수정용 모달 `JDialog` (페이지 숫자 검증 및 예외 처리) |
| **GUI (그래픽)** | `StatsPanel` | `JPanel` 상속 커스텀 패널, `paintComponent(Graphics g)`로 장르별 막대그래프 렌더링 |

---

## 4. 개발 환경 및 파일 구성
- **언어 및 JDK 버전:** Java (JDK 17 기준 작성, JDK 11 이상 정상 동작)
- **외부 라이브러리:** 없음 (Java 표준 라이브러리 및 Swing만 사용)
- **디렉터리 구조:**
  ```text
  project-root/
  ├── FinalProjectPPT.pdf
  ├── README.md
  ├── books.txt          # 샘플 도서 데이터 (실행 시 자동 로드 및 갱신)
  ├── quotes.txt         # 샘플 문장 데이터 (실행 시 자동 로드 및 갱신)
  └── src/
      ├── Book.java
      ├── Quote.java
      ├── ArchiveManager.java
      ├── FileManager.java
      ├── BookDialog.java
      ├── QuoteDialog.java
      └── MainFrame.java
  ```

---

## 5. 실행 방법

### 방법 A. 터미널(CLI)에서 컴파일 및 실행
프로젝트 최상위 폴더(`books.txt`, `quotes.txt`가 위치한 폴더)에서 아래 명령어를 순서대로 입력합니다.

```bash
# 1. 컴파일 (UTF-8 인코딩 지정)
javac -encoding UTF-8 -d out src/*.java

# 2. 실행
java -cp out MainFrame
```

### 방법 B. IDE(IntelliJ IDEA / Eclipse)에서 실행
1. 프로젝트를 열고 JDK 버전을 11 이상으로 설정합니다.
2. `src/MainFrame.java` 파일을 열어 `main()` 메소드를 실행합니다.
3. 실행 작업 디렉터리(Working Directory)가 프로젝트 최상위 폴더로 되어 있으면 `books.txt`, `quotes.txt` 샘플 데이터가 자동으로 불러와집니다.

---
