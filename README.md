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
- [Матрица покрытия](#матрица-покрытия)
- [Технологии](#технологии)
- [Структура проекта](#структура-проекта)
- [Принятые решения](#принятые-решения)
- [Запуск тестов](#-запуск-тестов)
- [Лучшие практики](#лучшие-практики)
- [Лицензия](#лицензия)

---

## 🚀 Быстрый старт

Требуется JDK 17.

```bash
git clone https://github.com/Electroniktm/rest_api_rest_assured_tests_1.git
cd rest_api_rest_assured_tests_1
gradlew clean test
```

Последний прогон: **28.11.2026 — 12 из 12 тестов зелёные** (локально, `gradlew clean test`). CI в этом задании не требуется, поэтому статус прогона фиксируется здесь вместо бейджа.

---

## 🌐 Тестируемый сервис

Учебный облачный Selenoid курса. Эндпоинт `https://selenoid.autotests.cloud` из занятия сейчас отвечает `301 Moved Permanently` на `https://selenoid.qa.guru` — в проекте новый адрес указан напрямую.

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

## 🧪 Матрица покрытия

| Эндпоинт / сценарий | Статус-код | Поля и счётчики | JSON Schema | Негатив |
|------|:------:|:------:|:------:|:------:|
| `GET /status` | ✅ | ✅ | ✅ | — |
| `GET /wd/hub/status` (basic auth) | ✅ | ✅ | ✅ | — |
| `GET /wd/hub/status` без auth / неверный пароль | — | — | — | ✅ 401 |
| `GET /api/unknown-resource` | — | — | — | ✅ 404 |

12 тестов в трёх классах:

| Класс | Тестов | Что покрывает |
|------|:------:|------|
| [`StatusTests.java`](src/test/java/tests/StatusTests.java) | 5 | Тесты `GET /status` из занятия, адаптированные под текущий ответ сервера (расширенная структура, динамический `total`, `opera` исчез из списка браузеров) |
| [`WdHubStatusTests.java`](src/test/java/tests/WdHubStatusTests.java) | 4 | Новые тесты по заданию: текст `Selenoid <версия> built at <дата>`, `ready: true`, JSON Schema |
| [`SelenoidNegativeTests.java`](src/test/java/tests/SelenoidNegativeTests.java) | 3 | Негативные: `401` без авторизации (плюс заголовок `WWW-Authenticate`), `401` с неверным паролем, `404` на несуществующий ресурс |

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

## 💡 Принятые решения

| Решение | Почему |
|------|------|
| **Устойчивая проверка текста версии** | Сервер уже отдаёт `Selenoid HEAD built at unknown` вместо `Selenoid 1.11.3 built at ...` — хардкод версии сломался бы при первом обновлении Selenoid |
| **Динамические счётчики вместо хардкода** | `total` в занятии был `5`, сейчас `25` и меняется вместе с нагрузкой на общий грид — проверяются инварианты, а не числа |
| **Прямой `baseURI` на `selenoid.qa.guru`** | `selenoid.autotests.cloud` отвечает `301`; при кросс-хостном редиректе basic auth ведёт себя ненадёжно |
| **Авторизация в `RequestSpecification`** | Позитивный сценарий получает готовую auth-спеку из `TestBase`, негативные тесты сознательно идут без неё |
| **Без Page Object** | Page Object — паттерн UI-автоматизации; общие настройки вынесены в `TestBase`, запросы — инлайн в тестах |

### Устойчивая проверка текста версии

Задание формулирует проверку как текст `Selenoid 1.11.3 built at...`, но живой сервер уже отдаёт другую сборку. Хардкод конкретной версии сломался бы при первом же обновлении Selenoid, поэтому проверяется формат текста — тот же формат зашит и в схему через pattern:

```java
.body("value.message", startsWith("Selenoid"))
.body("value.message", containsString("built at"))
```

```json
"message": {
  "type": "string",
  "pattern": "^Selenoid .+ built at .+$"
}
```

### Динамические счётчики вместо хардкода

В занятии тест проверял `total == 5`. Сервер общий для потока, счётчики меняются постоянно — тест проверяет согласованность значений, а не конкретные числа:

```java
assertTrue(total > 0, "total должен быть больше нуля");
assertTrue(used <= total, "used не может превышать total");
```

---

## ▶️ Запуск тестов

```bash
gradlew clean test                                    # все 12 тестов
gradlew test --tests "tests.StatusTests"              # только тесты занятия
gradlew test --tests "tests.WdHubStatusTests"         # только тесты по заданию
gradlew test --tests "tests.SelenoidNegativeTests"    # только негативные проверки
```

Адрес сервиса и учётные данные зашиты в [`TestBase.java`](src/test/java/tests/TestBase.java) — дополнительные параметры не нужны.

---

## 📐 Лучшие практики

| Практика | Реализация |
|------|------|
| **Централизованная конфигурация** | `baseURI`, auth-спека и логирование — в `TestBase.setUp()`, тесты получают готовую спецификацию |
| **Preemptive basic auth** | `RequestSpecBuilder` + `preemptive().basic(...)` — заголовок `Authorization` уходит с первым запросом, без лишнего handshake |
| **JSON Schema валидация** | Строгие схемы draft-07 в `schemas/`: `additionalProperties: false`, `required`, `const`, `pattern` |
| **Компактное логирование** | Фильтры в `TestBase` печатают для каждого запроса метод, URI и статус ответа; тело выводится только у маленьких эндпоинтов (`/wd/hub/status`, негативные), у объёмного `/status` — без тела |
| **Описательные имена тестов** | Понятные имена методов + `@DisplayName` на русском для читаемого отчёта |
| **UTF-8 по умолчанию** | `options.encoding` в `build.gradle`, `gradle.properties`, `jvmArgs` — русские `@DisplayName` не зависят от кодировки ОС |
| **Gradle Wrapper** | Проект собирается без установленного Gradle — версия зафиксирована в `gradle-wrapper.properties` |

---

## 📄 Лицензия

Этот проект создан в образовательных целях. Тестируемый сервис — учебный Selenoid курса [QA.GURU](https://qa.guru/) (`selenoid.qa.guru`).

---

<div align="center">

**Создано с ❤️ на REST Assured + JUnit 5**

[⬆ Наверх](#автотесты-rest-api-selenoid-на-rest-assured)

</div>
