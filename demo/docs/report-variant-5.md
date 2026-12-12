# SeatBooking · Нұсқаларды басқару және жүйені жаңарту

**Бағдарламалық қамтамасыз ету архитектурасы · Жеке практикалық жұмыс**

**Орындаған:** Сагатбек Маргулан=Штайн

**Күні:** 12.12.2026

**Вариант:** 5

**Репозиторий:** [umitmedeubekova-spec/seatbooking](https://github.com/umitmedeubekova-spec/seatbooking)

**Тармақ:** `ci-versioning` · **PR нысаны:** `main`

## 1. Вариант паспорты және бастапқы күй

| Параметр | Мәні |
| --- | --- |
| Өзгеріс түрі | Breaking · MAJOR |
| Қолжетімділік талабы | Нөлдік тоқтау |
| Жаңарту стратегиясы | Blue-Green |
| Вариант фокусы | v1 және v2-ні қатар қолдау, трафикті ауыстырғаннан кейін тексеру |
| Базалық код | Java 21, Maven Wrapper, Spring Boot, жадтағы бронь қоймасы, `StudentDirectory` порты |
| Нысаналы шығарылым | `v2.0.0` |
| v1 Sunset | 30.06.2027, 23:59:59 UTC |

Базалық кодта `GET /api/v1/bookings/{id}` студенттің аты-жөнін
`studentName` арқылы қайтарады. `/api/v2` аты мен тегін бөліп береді.
2.0.0-де v2 жауабындағы `checkInDate` өрісі `timeRange` нысанына ауысты.
Бір күндік броньда бастапқы және соңғы күн бірдей. POST сұранысы
`checkInDate` өрісін қабылдай береді. v1 денесі мен қате келісімшарты
сақталды. v1 көшу тақырыптары жаңа мерзіммен жаңартылды.

```json
{
  "id": 1,
  "firstName": "Айгерім",
  "lastName": "Сәрсен",
  "room": "A-101",
  "status": "CONFIRMED",
  "timeRange": {
    "startDate": "2026-09-01",
    "endDate": "2026-09-01"
  }
}
```

Алдыңғы нұсқалау шешімі ADR-003-те, ағымдағы JSON сұлбалары
OpenAPI v1/v2 файлдарында берілген. Таратпа материалындағы ADR-004/005
қағидалары мақсатты архитектурада қолданылды. Прототип анықтамалықты тек
бронь жасағанда шақырады. Ортақ ДҚ, пошта кезегі, SessionVerifier және
`/api/v2/bookings/me` сияқты оқу маршруттары өндірістік жоспарға жатады.
[ADR-003](adr/ADR-003-url-versioning-and-deprecation.md) · [OpenAPI v1](openapi-v1.json) · [OpenAPI v2](openapi-v2.json)

## 2. ADR-006

GitHub Flow, Conventional Commits, SemVer және өзгермейтін релиз тегтері
қабылданды. v1 қолдау мерзімі, Blue-Green ауыстыру кезеңдері, баламалар,
ортақ ДҚ мен сессия үйлесімділігі, метрика шектері және rollback шарттары
ADR-006 құжатында бекітілді. Негізгі шектер — p95 < 300 мс, күтпеген қате
< 1%, дұрыс оқу ≥ 99%, v1 тесттерінің өтуі 100%, басқа студенттің броны 0.
[ADR-006](adr/ADR-006.md)

## 3. UML Deployment Diagram

![SeatBooking Blue-Green UML Deployment Diagram](architecture/blue-green-deployment.png)

Ауыстыруға дейін веб пен ескі клиент трафигін Load Balancer басқарады.
Green жеке маршрутпен тексеріледі. Ауыстырудан кейін трафик Green-ге өтеді,
Blue 48 сағат rollback үшін жұмыс істейді. Екі орта ортақ ДҚ мен пошта
кезегін қолданады. Мониторинг шлюз арқылы нақты маршрутты тексереді.
Сызба тапсырмаға қоса берілген DOCX-тегі өндірістік көрініске негізделген.

## 4. Бір компонентті жаңғырту

`UniversityStudentAdapter` үшін Branch by Abstraction таңдалды.
Жоспар `StudentDirectory` порты арқылы оқшаулауды, екі іске асыруды
қатар сынауды және трафикті 10% → 50% → 100% ауыстыруды қамтиды.
Өту және rollback шектері бөлек кестеде берілген.
[Үш кезеңдік жаңғырту жоспары](architecture/student-directory-modernization.md)

## 5. CI және орындалу дәлелдері

| CI қадамы | Іске асырылуы |
| --- | --- |
| Құрастыру және тексеру | `./mvnw -B -ntp clean verify`, Java 21, v1 регрессиясы, v2 келісімшарты, ArchUnit, FF-2 прототип тексерісі |
| SemVer | Соңғы бастапқы коммиттен есептеу. PR-да merge candidate тексеріледі, нұсқа PR head SHA-дан алынады. Тұрақты тег жоқ болса база — `v1.0.0`. |
| JAR дайындау | Maven `revision` есептелген нұсқаны артефакттың атына және метадеректеріне қояды. Actions артефакті — `seatbooking-v2.0.0`, файлы — `seatbooking-2.0.0.jar`. |

[GitHub Actions workflow](../../.github/workflows/ci.yml) · [SemVer скрипті](../../.github/scripts/semver.py) · [GitHub PR оқиғалары](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#pull_request)

**Жергілікті дәлел.** Java 21 / Maven арқылы `clean verify` сәтті аяқталды.
9 тест өтті, қате мен өткізіп жіберілген тесттер саны — 0. Броньды оқу
анықтамалық таймауты мен байланыс үзілуінің имитациясында v1 және v2
жауаптарын сақтады. Нұсқалау скрипті `ci-versioning` тармағындағы
`feat(api)!: introduce v2 booking time range` коммитін MAJOR ретінде
танып, `v2.0.0` есептеді. JAR осы нұсқамен қайта жиналды.
Сынақ репозиторийінде `v1.4.2` тегінен мына нәтижелер тексерілді.

| Коммит | Өзгеріс | Келесі нұсқа |
| --- | --- | --- |
| `fix(read): handle missing results` | PATCH | `v1.4.3` |
| `feat(api): add optional filter` | MINOR | `v1.5.0` |
| `feat(api)!: introduce v2 booking time range` | MAJOR | `v2.0.0` |
| `refactor(api): replace response` + `BREAKING CHANGE:` footer | MAJOR | `v2.0.0` |

Орындау журналы мен JAR жұмыс бумасындағы `release/` каталогына салынды.
GitHub қосылымы репозиторийді оқу құқығын берді. Тармақтар жергілікті
Git bundle-де сақталды. GitHub PR және Actions журналы жарияланғаннан кейін
есепке қосылады.

## 6. Бақылау сұрақтарына жауаптар

1. **Неліктен Blue-Green ADR мен диаграммада жоспарланады?** CI тесттелген
   артефакт береді. Өнімдік трафикті ауыстыру екі ортаға, шлюзге, ортақ
   деректерге, мониторингке және жауапты адамның шешіміне тәуелді. ADR өту
   шарттарын, диаграмма түйіндер мен маршруттарды бекітеді.
2. **Rolling Update немесе Canary кезінде breaking өзгеріс неге қауіпті?**
   Шлюз v2 сұранысын v2 маршрутын білмейтін данаға жіберсе, клиент 404 алады.
   Бірдей URL-де екі пішім араласса, клиент жауапты оқи алмайды. Нұсқаланған URL,
   v2-ні тек оны қолдайтын ортаға бағыттау, v1 регрессиясы және аддитивті
   схема осы тәуекелді азайтады.
3. **Conventional Commits пен SemVer тәртіпке қалай әсер етеді?** Коммит
   авторы үйлесімділік деңгейін көрсетеді. CI келесі нұсқаны есептейді, ал PR
   тексерісі оны API өзгерісімен және көшу саясатымен салыстыруға мүмкіндік
   береді.
4. **Адаптер үшін қай паттерн тиімді?** Branch by Abstraction, себебі Java
   модулінде `StudentDirectory` порты бар және нұсқаларды конфигурация
   арқылы ауыстыруға болады. Strangler Fig шлюз арқылы жеке сервиске
   маршрутталатын компонентке қолайлы.
5. **Қай қадам ADR-006 бұзылуын тоқтатады?** `clean verify` v1 келісімшарты,
   архитектура және FF-2 регрессиясы бұзылса, CI-ды тоқтатады. Репозиторий
   баптауында **Build, architecture checks and SemVer** тексерісі `main`
   үшін міндетті деп белгіленеді.

## Пайдаланылған материалдар

- [SeatBooking-тің бұрынғы ADR-003 құжаты](adr/ADR-003-url-versioning-and-deprecation.md)
- [OMG UML 2.5.1](https://www.omg.org/spec/UML/2.5.1/)
- [Semantic Versioning 2.0.0](https://semver.org/)
- [Conventional Commits 1.0.0](https://www.conventionalcommits.org/)
- [RFC 9457 · Problem Details](https://www.rfc-editor.org/rfc/rfc9457)
- [RFC 9745 · Deprecation](https://www.rfc-editor.org/rfc/rfc9745)
- [RFC 8594 · Sunset](https://www.rfc-editor.org/rfc/rfc8594)
