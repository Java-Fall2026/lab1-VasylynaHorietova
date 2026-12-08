# Лабораторна робота №1 — варіант 5

Основи Java та модифікатори доступу.

![build](https://github.com/Java-Fall2026/lab1-VasylynaHorietova/actions/workflows/build.yml/badge.svg)

- Умова: https://github.com/Java-Univer-2025/Java-Univer-2025.github.io/blob/main/lab-01/README.md
- Домени та поля: https://github.com/Java-Univer-2025/Java-Univer-2025.github.io/blob/main/lab-01/tasks_2025_domains.md

## Структура

```
src/main/java/ua/common/BaseEntity.java   готовий клас, не змінюйте
src/main/java/ua/<домен>/model/           ваші сутності
src/main/java/ua/<домен>/util/            ValidationHelper, FormatHelper, <Домен>Utils
src/main/java/ua/<домен>/Main.java        демонстраційний клас
```

`<домен>` — коротка назва вашої предметної області: `hotel`, `library`, `parking` тощо.

## Як зібрати і запустити

```
./gradlew build
./gradlew run
```

У Windows замість `./gradlew` пишіть `gradlew.bat`.

Перед першим `run` впишіть свій клас у `build.gradle`:

```groovy
application {
    mainClass = 'ua.hotel.Main'
}
```

Після кожного пушу репозиторій збирається автоматично — стежте за бейджем угорі. Червоний бейдж = код не компілюється = робота не перевіряється.

## Чекліст здачі

- [ ] усі сутності варіанта успадковують `BaseEntity` і викликають `super()`
- [ ] поля `private`, сеттери тільки там, де в профілі стоїть ✎
- [ ] два класи створюються через `of(...)`, конструктор у них `private`
- [ ] валідація в конструкторах і сеттерах, повідомлення показує очікуване й отримане
- [ ] `ValidationHelper` і `FormatHelper` — package-private, `<Домен>Utils` — public
- [ ] два обчислювані методи з профілю
- [ ] `equals`, `hashCode`, `toString` у кожній сутності
- [ ] `Main` демонструє всі сценарії, зокрема невдалі
- [ ] `AI.md` заповнено
- [ ] бейдж зелений

## Здача

Код у цьому репозиторії + захист 5 хв. Без захисту робота не зарахована.

# Лабораторна робота №7 — Servlet та REST API

REST API поверх Jetty 12 та Jakarta Servlet 6.0 для роботи з репозиторіями аеропортів (`Airport`) і пасажирів (`Passenger`) у форматі JSON.

## Ендпоінти API

| Сутність | Метод | Шлях | Параметри | Коди статусів |
| :--- | :--- | :--- | :--- | :--- |
| Airports | GET | `/api/airports` | `city`, `minRating`, `maxRating`, `sort`, `order`, `limit`, `offset` | `200`, `400` |
| Airports | GET | `/api/airports/stats` | — | `200` |
| Airports | GET | `/api/airports/{id}` | `{id}` (IATA-код) | `200`, `404` |
| Airports | POST | `/api/airports` | JSON-тіло `Airport` | `201` (з `Location`), `400`, `409`, `415` |
| Airports | PUT | `/api/airports/{id}` | `{id}`, JSON-тіло `Airport` | `200`, `400`, `404`, `415` |
| Airports | DELETE | `/api/airports/{id}` | `{id}` | `204`, `404` |
| Passengers | GET | `/api/passengers` | `name`, `bornFrom`, `bornTo`, `sort`, `order`, `limit`, `offset` | `200`, `400` |
| Passengers | GET | `/api/passengers/stats` | — | `200` |
| Passengers | GET | `/api/passengers/{id}` | `{id}` (серія та номер паспорта) | `200`, `404` |
| Passengers | POST | `/api/passengers` | JSON-тіло `Passenger` | `201` (з `Location`), `400`, `409`, `415` |
| Passengers | PUT | `/api/passengers/{id}` | `{id}`, JSON-тіло `Passenger` | `200`, `400`, `404`, `415` |
| Passengers | DELETE | `/api/passengers/{id}` | `{id}` | `204`, `404` |

Непідтримувані методи на маршрутах повертають `405` у форматі `ApiError`, а невідомі шляхи — `404` у форматі `ApiError`.

## Невідомі поля та параметри запиту

У `ObjectMapper` вимкнено `DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES`, тому зайві поля в JSON-тілі запиту ігноруються без помилки, щоб клієнти могли надсилати розширені об'єкти зворотно сумісно. Натомість невідомі або некоректні параметри керування вибіркою (`sort`, `order`, `limit`, `offset`, фільтри діапазону) відхиляються з кодом `400` (`Bad Request`), а зайві query-параметри, які не належать до фільтрів чи пагінації, ігноруються, якщо не зачіпають валідацію.

## Паралельні запити в репозиторії

Потокобезпека `GenericRepository<T>` забезпечується синхронізацією мутацій і знімків стану на моніторі внутрішнього сховища (`synchronized (storage)`), при цьому поля репозиторію залишаються приватними. Перевірка наявності ключа та запис або заміна об'єкта (`add`, `replace`, `removeByIdentity`) виконуються в межах однієї атомарної критичної секції. Виконувати перевірку «чи є такий ключ» і запис окремими кроками не можна, оскільки між двома окремими операціями інший потік встигає змінити стан сховища, що призведе до втрати даних або двох успішних створень замість одного `201` і `409`.