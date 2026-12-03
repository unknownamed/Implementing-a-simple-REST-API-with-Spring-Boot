# 운동 기록 REST API

**운동 기록의 생성·조회·수정·삭제를 구현한 Spring Boot 개인 학습 프로젝트입니다.**

Controller → Service → Repository로 역할을 나누고, JPA와 H2를 사용해 데이터를 저장합니다. 요청·응답 DTO와 HTTP 상태 코드를 Postman으로 확인한 과정을 기록했습니다.

## API 시연

<img src="docs/images/spring-workout-api-demo.gif" width="720" alt="컴파일한 Spring 운동 기록 API의 생성 조회 수정 삭제 흐름">

[시연 영상 재생](https://cdn.jsdelivr.net/gh/unknownamed/Implementing-a-simple-REST-API-with-Spring-Boot@79125e5c8acada2df389be45314ce40fa4238a96/docs/demo/playback.mp4)

Java 17과 Gradle Wrapper로 JAR를 빌드하고 실행한 뒤, 실제 HTTP 요청·응답을 16:9 GIF로 정리했습니다. 초기 조회 → 생성(201) → 목록 조회 → 수정 → 상세 조회 → 삭제(204) → 빈 목록 확인 흐름입니다.

[빌드 명령과 실행 환경](docs/demo-capture.md)

`Java 17` · `Spring Boot 4.0.5` · `Spring Data JPA` · `H2` · `Gradle` · `Lombok`

[전체 학습 기록과 Postman 화면](LEARNING-NOTES.md) · [API Controller](src/main/java/com/unknown/crud/controller/WorkoutApiController.java)

## 요청·응답 미리보기

<img src="images/image%202.png" alt="운동 기록 API의 기존 Postman 실행 화면" width="440">

> 기존 Postman 실행 기록입니다. 여러 메서드의 요청·응답 화면은 학습 기록에서 확인할 수 있습니다.

## 운동 한 건을 생성하고 일부 값만 바로잡기

운동 기록에는 날짜·종류와 함께 무게, 세트, 반복 수, 거리, 시간 등이 들어갈 수 있습니다. 중량 운동을 기록한 뒤 반복 수를 잘못 적은 사실을 발견하면, 클라이언트는 처음 응답에서 받은 ID를 사용해 해당 한 건을 수정합니다. 전체 목록을 다시 보내거나 다른 운동 기록을 함께 바꿀 필요가 없습니다.

요청은 `/api/workouts`의 컨트롤러에서 시작합니다. 생성 요청은 서비스가 엔티티를 만들고 저장한 뒤 응답 DTO로 돌려주며 HTTP 상태는 `201`입니다. 수정은 `PATCH /api/workouts/{id}`로, 삭제는 같은 ID의 `DELETE`로 처리합니다. 삭제 성공 응답은 본문 없이 `204`입니다. 위 시연의 생성 응답 ID를 뒤의 상세 조회·수정 요청과 대조하면 모두 같은 기록을 다룬다는 것을 확인할 수 있습니다. [컨트롤러](src/main/java/com/unknown/crud/controller/WorkoutApiController.java) · [서비스](src/main/java/com/unknown/crud/service/WorkoutService.java) · [기록 엔티티](src/main/java/com/unknown/crud/entity/WorkoutRecord.java)

## API 구성

기본 URL: `http://localhost:8080/api/workouts`

| 메서드 | 경로 | 동작 | 성공 코드 |
| --- | --- | --- | --- |
| POST | `/api/workouts` | 운동 기록 생성 | 201 |
| GET | `/api/workouts` | 전체 기록 조회 | 200 |
| GET | `/api/workouts/{id}` | 단일 기록 조회 | 200 |
| PATCH | `/api/workouts/{id}` | 기록 수정 | 200 |
| DELETE | `/api/workouts/{id}` | 단일 기록 삭제 | 204 |
| DELETE | `/api/workouts` | 전체 기록 삭제 | 204 |

## 로컬 실행

`build.gradle`에서 Java 17 toolchain을 지정합니다. JDK 17을 준비하고 저장소에 포함된 Gradle Wrapper로 실행합니다.

```bash
git clone https://github.com/unknownamed/Implementing-a-simple-REST-API-with-Spring-Boot.git
cd Implementing-a-simple-REST-API-with-Spring-Boot
```

```powershell
# Windows
.\gradlew.bat bootRun
```

```bash
# macOS / Linux
sh ./gradlew bootRun
```

별도 DB 서버 없이 H2를 사용하는 구성입니다. 현재 설정에 파일 기반 영속 저장은 지정되어 있지 않습니다.

## 생성 요청 예시

`POST http://localhost:8080/api/workouts`에 `Content-Type: application/json`과 아래 본문을 보냅니다.

```json
{
  "workoutDate": "2026-10-01",
  "workoutType": "헬스",
  "weight": 40.0,
  "sets": 3,
  "reps": 12
}
```

`workoutDate`, `workoutType`은 엔티티의 필수 필드입니다. 달리기 기록에는 `distanceKm`, `durationMinutes`를 사용할 수 있습니다.

### 현재 구현 범위

시연에서는 달리기 5 km·30분을 기록하고 `{"durationMinutes":28}`만 보냅니다. 응답과 상세 재조회 모두 5 km·28분이며 날짜와 운동 종류도 유지됩니다. 선택 필드에 명시적으로 `null`을 보내면 해당 값이 지워집니다. 필수 날짜나 종류를 `null`로 바꾸려는 요청에는 400을 반환합니다. 필수값이 빠진 생성 요청도 400입니다. 삭제한 ID를 다시 조회·수정·삭제하면 세 요청 모두 404입니다.

## 구조

```mermaid
flowchart LR
    Client[Postman / HTTP Client] --> Controller[WorkoutApiController]
    Controller --> Service[WorkoutService]
    Service --> Repository[WorkoutRecordRepository]
    Repository --> H2[(H2)]
```

- [DTO](src/main/java/com/unknown/crud/dto/WorkoutDto.java): 생성·수정 요청 및 응답
- [Service](src/main/java/com/unknown/crud/service/WorkoutService.java): 트랜잭션과 CRUD 처리
- [Entity](src/main/java/com/unknown/crud/entity/WorkoutRecord.java): 운동 기록 필드
- [학습 기록](LEARNING-NOTES.md): 개발 과정, 구조 설명, 실행 결과
