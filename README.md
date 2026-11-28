# Автотесты REST API Selenoid на REST Assured

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![REST Assured](https://img.shields.io/badge/REST%20Assured-6.0.0-green.svg)](https://github.com/rest-assured/rest-assured)
[![json-schema-validator](https://img.shields.io/badge/json--schema--validator-6.0.0-blue.svg)](https://github.com/rest-assured/rest-assured/tree/master/json-schema-validator)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-5.14-green.svg)](https://junit.org/junit5/)
[![Gradle](https://img.shields.io/badge/Gradle-8.6-blue.svg)](https://gradle.org/)
[![Selenoid](https://img.shields.io/badge/Selenoid-cloud-lightgrey.svg)](https://aerokube.com/selenoid/)

> API-автотесты учебного облачного Selenoid ([selenoid.qa.guru](https://selenoid.qa.guru)) на REST Assured 6 и JUnit 5: позитивные проверки статуса и счётчиков, валидация ответов по JSON Schema (draft-07), негативные проверки авторизации. Домашнее задание модуля 5 «Тестирование API, Бэкенда и БД» (QA.GURU | Java, 44 поток). (обновлено 28.11.2026)

---

## 📋 Содержание

- [Обзор](#обзор)
- [Технологии](#технологии)
- [Тестируемый сервис](#-тестируемый-сервис)
- [Структура проекта](#структура-проекта)
- [Покрытие тестами](#-покрытие-тестами)
- [Принятые решения](#-принятые-решения)
- [Запуск тестов](#-запуск-тестов)
- [Лучшие практики](#-лучшие-практики)
- [Конфигурация](#-конфигурация)
- [Лицензия](#-лицензия)

---

## 🎯 Обзор

Проект — автоматизация REST API учебного Selenoid. Три тест-класса, **12 тестов**:

- **`StatusTests`** — тесты `GET /status`, перенесённые из занятия и адаптированные под текущий ответ сервера
- **`WdHubStatusTests`** — новые тесты по заданию: текст версии `Selenoid <версия> built at <дата>`, `ready: true`, JSON Schema
- **`SelenoidNegativeTests`** — негативные проверки: 401 без авторизации, 401 с неверным паролем, 404 на несуществующий ресурс

Прогон локальный, без CI: `gradlew clean test` — все 12 тестов зелёные.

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

## 🌐 Тестируемый сервис

Учебный облачный Selenoid курса. Эндпоинт `https://selenoid.autotests.cloud` из занятия сейчас отвечает `301 Moved Permanently` на `https://selenoid.qa.guru`, поэтому в проекте новый адрес указан напрямую.

| Метод | Путь | Auth | Что возвращает |
|------|------|------|------|
| GET | `/status` | не нужна | счётчики слотов (`total`, `used`, `queued`, `pending`, warm/hot-пулы), списки `warmSlots`/`hotSlots`, роутинг `poolRouting`, доступные браузеры `browsers` |
| GET | `/wd/hub/status` | basic `user1` / `1234` | `{"value": {"message": "Selenoid <версия> built at <дата>", "ready": true}}` |
| GET | любой неизвестный путь | — | `404 page not found` (`text/plain`) |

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
        │       ├── TestBase.java                 # baseURI, basic auth, логирование при падении
        │       ├── StatusTests.java              # Тесты /status (адаптированы под текущий ответ)
        │       ├── WdHubStatusTests.java         # Новые тесты /wd/hub/status по заданию
        │       └── SelenoidNegativeTests.java    # Негативные проверки
        └── resources/
            └── schemas/
                ├── status_response_schema.json   # Схема ответа /status (draft-07)
                └── wd_hub_status_schema.json     # Схема ответа /wd/hub/status (draft-07)
```

---

## 🧪 Покрытие тестами

### Тесты статуса Selenoid ([`StatusTests.java`](src/test/java/tests/StatusTests.java))

Перенесены из занятия и адаптированы: сервер теперь отдаёт расширенный ответ (warm/hot-пулы, `poolRouting`), `total` стал динамическим, браузер `opera` исчез из списка.

| Тест | Описание | Тип |
|------|------|------|
| `status200Test` | `GET /status` отвечает `200` | ✅ Сценарий успеха |
| `requiredKeysTest` | В ответе присутствуют все 12 ключей верхнего уровня (`total`…`browsers`) | ✅ Сценарий успеха |
| `countersTest` | Счётчики согласованы: `total > 0`, `used ≤ total`, `used/queued/pending ≥ 0` | ✅ Сценарий успеха |
| `browsersTest` | Доступны `chrome` и `firefox`, у каждого есть версии | ✅ Сценарий успеха |
| `statusSchemaTest` | Ответ валидируется по JSON Schema (`status_response_schema.json`) | ✅ Сценарий успеха |

### Тесты по заданию ([`WdHubStatusTests.java`](src/test/java/tests/WdHubStatusTests.java))

| Тест | Описание | Тип |
|------|------|------|
| `status200Test` | `GET /wd/hub/status` с basic auth отвечает `200` и `application/json` | ✅ Сценарий успеха |
| `readyTrueTest` | Selenoid готов к работе: `value.ready == true` | ✅ Сценарий успеха |
| `messageTextTest` | Текст версии в формате `Selenoid <версия> built at <дата>` | ✅ Сценарий успеха |
| `schemaTest` | Ответ валидируется по JSON Schema (`ready: const true`, pattern на `message`) | ✅ Сценарий успеха |

### Негативные проверки ([`SelenoidNegativeTests.java`](src/test/java/tests/SelenoidNegativeTests.java))

| Тест | Описание | Тип |
|------|------|------|
| `unauthorized401Test` | Запрос статуса без авторизации отклоняется: `401` + `WWW-Authenticate: Basic realm="Selenoid"` | ❌ Отрицательный |
| `wrongPassword401Test` | Запрос с неверным паролем отклоняется: `401` | ❌ Отрицательный |
| `notFound404Test` | Несуществующий ресурс: `404`, `text/plain`, body `404 page not found` | ❌ Отрицательный |

---

## 💡 Принятые решения

### Устойчивая проверка текста версии

Задание формулирует проверку как текст `Selenoid 1.11.3 built at...`, но живой сервер уже отдаёт другую сборку: ранее — `Selenoid 1.11.3 built at ...`, на момент написания — `Selenoid HEAD built at unknown`. Хардкод версии сломался бы при первом обновлении Selenoid, поэтому проверяется формат текста, а не конкретная версия:

```java
.body("value.message", startsWith("Selenoid"))
.body("value.message", containsString("built at"))
```

Тот же формат зашит в схему (`wd_hub_status_schema.json`) через pattern `^Selenoid .+ built at .+$`, а `value.ready` проверен через `const: true`.

### Динамические счётчики вместо хардкода

В занятии тест проверял `total == 5`, сейчас сервер отдаёт `total == 25`, и значение меняется вместе с нагрузкой на общий грид. Тест проверяет инварианты счётчиков (`total > 0`, `used ≤ total`), а не конкретные числа:

```java
assertTrue(total > 0, "total должен быть больше нуля");
assertTrue(used <= total, "used не может превышать total");
```

### Прямой baseURI без редиректа

`baseURI` указывает сразу на `selenoid.qa.guru`. При запросе через `selenoid.autotests.cloud` ответ отдаёт `301`, и basic auth при кросс-хостном редиректе ведёт себя ненадёжно — прямой адрес исключает этот класс проблем.

### Авторизация — в RequestSpecification

Базовый позитивный сценарий авторизуется через `authorizedRequest` (preemptive basic в `RequestSpecBuilder`), негативные тесты сознательно идут без него — так видно, что каждый тест проверяет именно свой сценарий.

### Без Page Object

Page Object — паттерн UI-автоматизации, для API-тестов он не применяется. Общие настройки вынесены в `TestBase`, запросы выполняются инлайн в тестах — уровень абстракции соответствует масштабу проекта.

---

## ▶️ Запуск тестов

```bash
gradlew clean test                                    # все 12 тестов
```

```bash
gradlew test --tests "tests.WdHubStatusTests"         # только тесты по заданию
gradlew test --tests "tests.SelenoidNegativeTests"    # только негативные проверки
```

Требуется JDK 17. Адрес сервиса и учётные данные зашиты в [`TestBase.java`](src/test/java/tests/TestBase.java), поэтому дополнительные параметры не нужны.

---

## 📐 Лучшие практики

| Практика | Реализация |
|------|------|
| **Централизованная конфигурация** | `baseURI`, auth-спека и логирование — в `TestBase.setUp()`, тесты получают готовую спецификацию |
| **Preemptive basic auth** | `RequestSpecBuilder` + `preemptive().basic(...)` — заголовок `Authorization` уходит с первым запросом, без лишнего handshake |
| **JSON Schema валидация** | Строгие схемы draft-07 в `schemas/`: `additionalProperties: false`, `required`, `const`, `pattern` |
| **Логирование без шума** | `enableLoggingOfRequestAndResponseIfValidationFails()` — полные логи только при упавшем тесте |
| **Описательные имена тестов** | Понятные имена методов + `@DisplayName` на русском для читаемого отчёта |
| **UTF-8 по умолчанию** | `options.encoding` в `build.gradle`, `gradle.properties`, `jvmArgs` — русские `@DisplayName` не зависят от кодировки ОС |
| **Gradle Wrapper** | Проект собирается без установленного Gradle — версия зафиксирована в `gradle-wrapper.properties` |

---

## 🔧 Конфигурация

Базовая настройка — в [`TestBase.java`](src/test/java/tests/TestBase.java):

```java
@BeforeAll
public static void setUp() {
    RestAssured.baseURI = "https://selenoid.qa.guru";
    RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

    authorizedRequest = new RequestSpecBuilder()
            .setAuth(preemptive().basic("user1", "1234"))
            .build();
}
```

---

## 📄 Лицензия

Этот проект создан в образовательных целях. Тестируемый сервис — учебный Selenoid курса [QA.GURU](https://qa.guru/) (`selenoid.qa.guru`).

---

<div align="center">

**Создано с ❤️ на REST Assured + JUnit 5**

[⬆ Наверх](#автотесты-rest-api-selenoid-на-rest-assured)

</div>
