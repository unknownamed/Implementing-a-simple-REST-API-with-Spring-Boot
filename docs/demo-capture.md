# Spring Workout API 실행 GIF

원본 프로젝트를 JDK 17과 저장소의 Gradle 9.4.1 Wrapper로 빌드하고, 생성된 Spring Boot 4.0.5 JAR를 실행했습니다. GIF는 실제 HTTP 요청 본문·응답 본문·상태 코드를 1280×720 프레임으로 구성한 기록입니다.

## 빌드와 실행

```powershell
.\gradlew.bat --no-daemon bootJar
java -jar build/libs/CRUD-0.0.1-SNAPSHOT.jar --server.port=18080
```

캡처에는 매번 새 로컬 포트와 H2 메모리 DB를 사용했습니다. 위 명령에서는 18080을 사용합니다.

## 확인한 요청

| 순서 | 요청 | 확인한 결과 |
| --- | --- | --- |
| 1 | GET `/api/workouts` | 200, 빈 배열 |
| 2 | POST `/api/workouts` | 201, 새 ID 및 거리 5.0 |
| 3 | GET `/api/workouts` | 200, 생성한 기록 1개 |
| 4 | PATCH `/api/workouts/{id}` | 200, 거리 5.0 유지 / 시간 30 → 28분 |
| 5 | GET `/api/workouts/{id}` | 200, 변경 값 유지 |
| 6 | DELETE `/api/workouts/{id}` | 204, 응답 본문 없음 |
| 7 | GET `/api/workouts` | 200, 빈 배열 |

생성에는 날짜·종류·거리·시간을 보냈고, 수정에는 `{"durationMinutes":28}`만 보냈습니다. 다음 상세 조회에서도 날짜·종류·거리와 바뀐 시간이 유지됐습니다.
