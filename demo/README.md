# Жатақхана орнын брондау API (hostel-booking)

Жатақханада орын брондауға арналған шағын REST API. Студенттің сыртқы университет
базасында бар-жоғын тексеріп, брондауды екі API нұсқасында (`/api/v1`, `/api/v2`)
қайтарады. Оқу жобасы: интеграция, қорғаныс үлгілері және API үйлесімділігі.

## 1. Талаптар

| Талап | Нұсқа | Қайдан алынды |
|---|---|---|
| JDK | 21 | `pom.xml`, `java.version=21` |
| Maven | 3.9+ немесе жобадағы `./mvnw` (Maven Wrapper) | `mvnw`, `.mvn/wrapper/maven-wrapper.properties` |
| Дерекқор | жоқ | деректер жадында (`ConcurrentHashMap`) сақталады |
| Spring Boot | 4.2.0 | `pom.xml`, parent |
| springdoc-openapi | 3.2.1 | `pom.xml` |
| Resilience4j | 2.4.0 | `pom.xml` |

Дерекқор қосылмаған: PostgreSQL, MySQL немесе H2 орнату қажет емес. Қосымша қайта
қосылса, барлық брондаулар тазаланады.

JDK орнатылғанын тексеру:

```bash
java -version
```

`21` (немесе одан жаңа) көрсетуі керек. Егер `java` табылмаса, `JAVA_HOME`-ты
JDK бумасына көрсету керек:

```bash
export JAVA_HOME=/жол/пәрмен/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"
```

## 2. Іске қосу

`src/main/resources/application.properties` ішінде тексеру керек екі топ баптау бар:

```properties
# Сыртқы студенттер базасының мекенжайы (нақты мекенжаймен ауыстыру керек)
integration.university.base-url=https://university.example/api

# Retry және circuit breaker баптаулары
resilience4j.retry.instances.university.max-attempts=3
resilience4j.circuitbreaker.instances.university.failure-rate-threshold=50
```

`server.port` файлда жазылмаған, сондықтан әдепкі **8080** порты қолданылады.

Іске қосу:

```bash
cd demo
./mvnw spring-boot:run
```

Windows-та: `mvnw.cmd spring-boot:run`.

Қосымша мекенжайы: `http://localhost:8080`. Терминалда
`Tomcat started on port 8080` жолы пайда болса, қосымша дайын.

Басқа портта іске қосу:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8099
```

Тез тексеру:

```bash
curl -s http://localhost:8080/api/v2/bookings/1
```

`POST /api/v2/bookings` нақты сыртқы базасыз 503 `STUDENT_SERVICE_UNAVAILABLE`
қайтарады. Бұл күтілетін мінез-құлық, қате емес.

## 3. API құжаттамасы

Swagger UI: `http://localhost:8080/swagger-ui.html`

| Не | Мекенжай |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| v1 контракты (JSON) | `http://localhost:8080/v3/api-docs/v1` |
| v2 контракты (JSON) | `http://localhost:8080/v3/api-docs/v2` |

Swagger UI-да жоғары оң жақтағы тізімнен **v1** немесе **v2** тобын таңдау керек:
әр нұсқаның контракты бөлек (`config/OpenApiConfig`).

| Әдіс | Жол | Күйі | Сипаттама |
|---|---|---|---|
| GET | `/api/v1/bookings/{id}` | ескірген | Брондау; аты-жөні бір `studentName` өрісінде |
| GET | `/api/v2/bookings/{id}` | ағымдағы | Брондау; `firstName`, `lastName`, `timeRange` |
| POST | `/api/v2/bookings` | ағымдағы | Жаңа брондау; студентті сыртқы базадан тексереді |

v1 жауаптарына `Deprecation`, `Sunset`, `Link` тақырыптары қосылады
(`web/ApiDeprecationFilter`). Барлық қателер RFC 9457 `application/problem+json`
форматында қайтады, тұрақты `code` өрісімен (`web/ApiExceptionHandler`).

## 4. Жоба құрылымы

```
demo/
├── pom.xml
├── mvnw, mvnw.cmd
├── README.md
├── qorytyndy.txt
├── docs/
│   ├── integration-and-compatibility.md   интеграция және үйлесімділік
│   ├── openapi-v1.json, openapi-v2.json   генерацияланған контракттар
│   ├── report-variant-5.md                5-нұсқа бойынша есеп
│   └── adr/                               ADR-003 және ADR-006
└── src/
    ├── main/
    │   ├── java/com/example/demo/
    │   │   ├── DemoApplication.java
    │   │   ├── booking/                 Booking, BookingStatus, BookingService, BookingMapper
    │   │   │   ├── api/v1/              v1 DTO және контроллер
    │   │   │   └── api/v2/              v2 DTO және контроллер
    │   │   ├── student/                 Student, StudentDirectory, қателер
    │   │   ├── integration/
    │   │   │   ├── university/          UniversityStudentAdapter, UniversityStudentDto
    │   │   │   └── IntegrationConfig.java
    │   │   ├── web/                     ApiExceptionHandler, ApiDeprecationFilter
    │   │   └── config/                  OpenApiConfig
    │   └── resources/application.properties
    └── test/java/com/example/demo/      модульдік, келісімшарттық және архитектуралық тесттер
```

## 5. Тесттерді іске қосу

```bash
cd demo
./mvnw test
```

Күтілетін нәтиже — `Tests run: 9, Failures: 0, Errors: 0`.

Бір тестті ғана жүргізу:

```bash
./mvnw test -Dtest=BookingV1ContractTest
```

| Тест | Нені тексереді |
|---|---|
| `BookingV1ContractTest` | v1 JSON, 404 және ескіру тақырыптары |
| `BookingReadFitnessTest` | v1/v2 оқу жолы, оның ішінде анықтамалық таймауты мен байланыс үзілуі |
| `ArchitectureTest` | Брондау модулінің сыртқы адаптерге тәуелділігін шектеу |
| `UniversityStudentAdapterTest` | Сыртқы жаңа өрістерге адаптер төзімді, аты-жөні дұрыс бөлінеді |
| `StudentUnavailableProblemTest` | База қолжетімсіз болса 503 және `STUDENT_SERVICE_UNAVAILABLE` |
| `DemoApplicationTests` | Spring контексті қатесіз көтеріледі |

## 6. Қосымша құжаттама

- [5-нұсқа есебі](docs/report-variant-5.md)
- [ADR-006 · Нұсқаларды басқару және жаңарту](docs/adr/ADR-006.md)
- [ADR-003: URL жолындағы нұсқалау және ескіру саясаты](docs/adr/ADR-003-url-versioning-and-deprecation.md)
- [Интеграция және үйлесімділік](docs/integration-and-compatibility.md)
- [OpenAPI v1](docs/openapi-v1.json), [OpenAPI v2](docs/openapi-v2.json)

## 7. Құжаттама картасы

| Құжат | Қандай сұраққа жауап береді | Қайда орналасқан |
|---|---|---|
| README | Жобаны қалай орнатып, іске қосып, тексеру керек? | `README.md` |
| Javadoc | Класс пен әдіс не істейді, қандай қате лақтырады? | `src/main/java/com/example/demo/` ішіндегі Javadoc |
| Swagger UI | Эндпоинттер қандай, қандай параметр мен жауап күтіледі? | `http://localhost:8080/swagger-ui.html` |
| ADR | Неге нұсқау URL-де, v1 неге және қашан ескіреді? | `docs/adr/ADR-003-url-versioning-and-deprecation.md` |
| Конфигурация | Сыртқы жүйе мекенжайы, retry және circuit breaker баптаулары қандай? | `src/main/resources/application.properties` |
| Интеграция құжаты | Қате кодтары, нұсқалау саясаты, чек-лист | `docs/integration-and-compatibility.md` |
