# Автотесты REST API Selenoid на REST Assured

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![REST Assured](https://img.shields.io/badge/REST%20Assured-6.0.0-green.svg)](https://github.com/rest-assured/rest-assured)
[![json-schema-validator](https://img.shields.io/badge/json--schema--validator-6.0.0-blue.svg)](https://github.com/rest-assured/rest-assured/tree/master/json-schema-validator)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-5.14-green.svg)](https://junit.org/junit5/)
[![Gradle](https://img.shields.io/badge/Gradle-8.6-blue.svg)](https://gradle.org/)
[![Selenoid](https://img.shields.io/badge/Selenoid-cloud-lightgrey.svg)](https://aerokube.com/selenoid/)

> API-автотесты учебного облачного Selenoid ([selenoid.qa.guru](https://selenoid.qa.guru)) на REST Assured 6 и JUnit 5: проверки статуса и счётчиков слотов, валидация ответов по JSON Schema (draft-07), негативные проверки авторизации. Домашнее задание модуля 5 «Тестирование API, Бэкенда и БД» (QA.GURU | Java, 44 поток). (обновлено 28.11.2026)

---

## 📋 Содержание

- [Быстрый старт](#быстрый-старт)
- [Тестируемый сервис](#тестируемый-сервис)
- [Покрытие тестами](#-покрытие-тестами)
- [Технологии](#технологии)
- [Структура проекта](#структура-проекта)
- [Запуск тестов](#-запуск-тестов)
- [Конфигурация](#-конфигурация)
- [Лучшие практики](#лучшие-практики)
- [Лицензия](#-лицензия)

---

## 🚀 Быстрый старт

Требуется JDK 17.

```bash
git clone https://github.com/Electroniktm/rest_api_rest_assured_tests_1.git
cd rest_api_rest_assured_tests_1
gradlew clean test
```

---

## 🌐 Тестируемый сервис

Учебный облачный Selenoid курса — [selenoid.qa.guru](https://selenoid.qa.guru).

| Метод | Путь | Auth | Что возвращает |
|------|------|------|------|
| GET | `/status` | не нужна | счётчики слотов (`total`, `used`, `queued`, `pending`, warm/hot-пулы), списки `warmSlots`/`hotSlots`, роутинг `poolRouting`, доступные браузеры `browsers` |
| GET | `/wd/hub/status` | basic `user1` / `1234` | статус WebDriver: сообщение с версией Selenoid и флаг готовности |
| GET | любой неизвестный путь | — | `404 page not found` (`text/plain`) |

### Примеры запросов

```bash
# статус Selenoid — авторизация не нужна
curl https://selenoid.qa.guru/status

# статус WebDriver-эндпоинта — basic auth
curl -u user1:1234 https://selenoid.qa.guru/wd/hub/status

# тот же запрос без авторизации — ожидаем 401
curl -i https://selenoid.qa.guru/wd/hub/status
```

Ответ `GET /wd/hub/status`:

```json
{
  "value": {
    "message": "Selenoid HEAD built at unknown",
    "ready": true
  }
}
```

Ответ `GET /status` (сокращённо):

```json
{
  "total": 25,
  "used": 0,
  "queued": 0,
  "pending": 0,
  "warmReady": 4,
  "warmTotal": 4,
  "hotReady": 8,
  "hotTotal": 8,
  "warmSlots": [ ... ],
  "hotSlots": [ ... ],
  "poolRouting": { ... },
  "browsers": { "android": { ... }, "chrome": { ... }, "firefox": { ... } }
}
```

---

## 🧪 Покрытие тестами

| Эндпоинт / сценарий | Статус-код | Поля и счётчики | JSON Schema | Негатив |
|------|:------:|:------:|:------:|:------:|
| `GET /status` | ✅ | ✅ | ✅ | — |
| `GET /wd/hub/status` (basic auth) | ✅ | ✅ | ✅ | — |
| `GET /wd/hub/status` без auth / неверный пароль | — | — | — | ✅ 401 |
| `GET /api/unknown-resource` | — | — | — | ✅ 404 |

12 тестов в трёх классах:

| Класс | Тестов | Что покрывает |
|------|:------:|------|
| [`StatusTests.java`](src/test/java/tests/StatusTests.java) | 5 | Позитивные тесты `GET /status`: статус-код, состав ключей, согласованность счётчиков слотов, наличие браузеров с версиями, JSON Schema |
| [`WdHubStatusTests.java`](src/test/java/tests/WdHubStatusTests.java) | 4 | Тесты `GET /wd/hub/status`: статус-код и `content-type`, готовность Selenoid (`ready: true`), текст версии в формате `Selenoid <версия> built at <дата>`, JSON Schema |
| [`SelenoidNegativeTests.java`](src/test/java/tests/SelenoidNegativeTests.java) | 3 | Негативные проверки: `401` без авторизации (плюс заголовок `WWW-Authenticate`), `401` с неверным паролем, `404` на несуществующий ресурс |

---

## 🛠 Технологии

| Категория | Технология | Версия |
|------|------|---------|
| **Язык** | Java | 17 |
| **HTTP-клиент** | REST Assured | 6.0.0 |
| **Валидация схем** | json-schema-validator | 6.0.0 |
| **Тестовый фреймворк** | JUnit Jupiter | 5.14.3 |
| **Сборка** | Gradle (wrapper) | 8.6 |
| **Тестируемый сервис** | Selenoid | Облачный `selenoid.qa.guru` |

---

## 📁 Структура проекта

```
rest_api_rest_assured_tests_1/
├── build.gradle                                  # Конфигурация сборки и зависимости
├── settings.gradle                               # Имя проекта
├── gradle.properties                             # file.encoding=UTF-8
├── gradlew / gradlew.bat / gradle/wrapper/       # Gradle Wrapper 8.6
└── src/
    └── test/
        ├── java/
        │   └── tests/
        │       ├── TestBase.java                 # baseURI, basic auth, логирование
        │       ├── StatusTests.java              # Тесты GET /status
        │       ├── WdHubStatusTests.java         # Тесты GET /wd/hub/status
        │       └── SelenoidNegativeTests.java    # Негативные проверки
        └── resources/
            └── schemas/
                ├── status_response_schema.json   # Схема ответа /status (draft-07)
                └── wd_hub_status_schema.json     # Схема ответа /wd/hub/status (draft-07)
```

---

## ▶️ Запуск тестов

```bash
gradlew clean test                                    # все 12 тестов
gradlew test --tests "tests.StatusTests"              # только тесты /status
gradlew test --tests "tests.WdHubStatusTests"         # только тесты /wd/hub/status
gradlew test --tests "tests.SelenoidNegativeTests"    # только негативные проверки
```

Адрес сервиса и учётные данные зашиты в [`TestBase.java`](src/test/java/tests/TestBase.java) — дополнительные параметры не нужны.

---

## 🔧 Конфигурация

Базовая настройка — в [`TestBase.java`](src/test/java/tests/TestBase.java):

```java
static {
    // компактный лог каждого запроса: метод, URI и строка статуса ответа
    RestAssured.filters(
            new RequestLoggingFilter(METHOD),
            new RequestLoggingFilter(URI),
            new ResponseLoggingFilter(STATUS)
    );
}

@BeforeAll
public static void setUp() {
    RestAssured.baseURI = "https://selenoid.qa.guru";

    authorizedRequest = new RequestSpecBuilder()
            .setAuth(preemptive().basic("user1", "1234"))
            .build();
}
```

---

## 📐 Лучшие практики

| Практика | Реализация |
|------|------|
| **Централизованная конфигурация** | `baseURI`, auth-спека и логирование — в `TestBase`, тесты получают готовую спецификацию |
| **Preemptive basic auth** | `RequestSpecBuilder` + `preemptive().basic(...)` — заголовок `Authorization` уходит с первым запросом |
| **JSON Schema валидация** | Строгие схемы draft-07 в `schemas/`: `additionalProperties: false`, `required`, `const`, `pattern` |
| **Компактное логирование** | Фильтры печатают для каждого запроса метод, URI и статус ответа; тело — только у маленьких эндпоинтов |
| **Описательные имена тестов** | Понятные имена методов + `@DisplayName` на русском для читаемого отчёта |
| **Gradle Wrapper** | Проект собирается без установленного Gradle — версия зафиксирована в `gradle-wrapper.properties` |

---

## 📄 Лицензия

Этот проект создан в образовательных целях. Тестируемый сервис — учебный Selenoid курса [QA.GURU](https://qa.guru/) (`selenoid.qa.guru`).

---

<div align="center">

**Создано с ❤️ на REST Assured + JUnit 5**

[⬆ Наверх](#автотесты-rest-api-selenoid-на-rest-assured)

</div>
