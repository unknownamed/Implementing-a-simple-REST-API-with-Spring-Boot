# 운동 기록 REST API

운동 기록을 생성, 조회, 수정, 삭제하는 Spring Boot REST API입니다. Controller, Service, Repository로 역할을 나누고 JPA와 H2로 데이터를 저장합니다. 요청과 응답은 DTO로 주고받습니다.

<img src="docs/images/spring-workout-api-demo.gif" width="720" alt="운동 기록 API의 생성, 조회, 수정, 삭제 요청과 응답 시연">

[시연 영상 재생](https://cdn.jsdelivr.net/gh/unknownamed/Implementing-a-simple-REST-API-with-Spring-Boot@79125e5c8acada2df389be45314ce40fa4238a96/docs/demo/playback.mp4) · [빌드 명령과 캡처 환경](docs/demo-capture.md)

`Java 17` · `Spring Boot 4.0.5` · `Spring Data JPA` · `H2` · `Gradle` · `Lombok`

| 항목 | 내용 |
| --- | --- |
| 기간 | 2026.05.08 ~ 2026.05.10 (이후 문서 정리) |
| 형태 | 개인 실습 |

## 주요 기능

기본 URL은 `http://localhost:8080/api/workouts`입니다.

| 메서드 | 경로 | 동작 | 성공 코드 |
| --- | --- | --- | --- |
| POST | `/api/workouts` | 운동 기록 생성 | 201 |
| GET | `/api/workouts` | 전체 기록 조회 | 200 |
| GET | `/api/workouts/{id}` | 단일 기록 조회 | 200 |
| PATCH | `/api/workouts/{id}` | 기록 수정 | 200 |
| DELETE | `/api/workouts/{id}` | 단일 기록 삭제 | 204 |
| DELETE | `/api/workouts` | 전체 기록 삭제 | 204 |

운동 날짜와 종류는 필수이고, 무게·세트·반복 수 또는 거리·시간은 선택입니다. 수정은 보낸 필드만 바꿉니다. 필수값이 빠진 생성 요청이나 필수값을 `null`로 바꾸는 수정 요청은 400을, 없는 ID는 404를 돌려줍니다.

## 실행 결과

JAR를 빌드해 실행한 뒤 보낸 요청과 응답입니다. 데이터는 H2 메모리 DB에 있습니다.

```text
GET    /api/workouts      200  []
POST   /api/workouts      201  {"distanceKm":null,"durationMinutes":null,"id":1,"reps":12,"sets":3,"weight":40.0,"workoutDate":"2026-10-01","workoutType":"헬스"}
PATCH  /api/workouts/1    200  {"distanceKm":null,"durationMinutes":null,"id":1,"reps":10,"sets":3,"weight":40.0,"workoutDate":"2026-10-01","workoutType":"헬스"}
GET    /api/workouts/1    200  (reps 10 유지)
POST   /api/workouts      400  (workoutDate 없음)
DELETE /api/workouts/1    204  (본문 없음)
GET    /api/workouts/1    404
```

생성 요청의 본문은 다음과 같습니다.

```json
{
  "workoutDate": "2026-10-01",
  "workoutType": "헬스",
  "weight": 40.0,
  "sets": 3,
  "reps": 12
}
```

수정 요청은 `{"reps": 10}`만 보냈습니다. 달리기 기록에는 `distanceKm`, `durationMinutes`를 씁니다.

## 실행 방법

JDK 17이 필요하고 Gradle은 저장소의 Wrapper를 씁니다. 위 결과는 Windows에서 `bootJar`로 만든 JAR를 `java -jar build/libs/CRUD-0.0.1-SNAPSHOT.jar --server.port=18434`로 실행해 확인했습니다.

```bash
git clone https://github.com/unknownamed/Implementing-a-simple-REST-API-with-Spring-Boot.git
cd Implementing-a-simple-REST-API-with-Spring-Boot
./gradlew bootRun          # Windows: .\gradlew.bat bootRun
```

별도 DB 서버 없이 H2를 쓰며, 데이터를 파일에 저장하는 설정은 없습니다.

## 구조

```text
src/main/java/com/unknown/crud/
├── controller/WorkoutApiController.java   요청 처리
├── service/WorkoutService.java            CRUD와 수정 로직
├── repository/WorkoutRecordRepository.java
├── entity/WorkoutRecord.java              운동 기록 엔티티
└── dto/WorkoutDto.java                    생성·수정 요청과 응답
```

```mermaid
flowchart LR
    Client[Postman / HTTP Client] --> Controller[WorkoutApiController]
    Controller --> Service[WorkoutService]
    Service --> Repository[WorkoutRecordRepository]
    Repository --> H2[(H2)]
```

## 참고

- [학습 기록과 Postman 화면](LEARNING-NOTES.md)
