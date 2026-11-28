# rest_api_rest_assured_tests_1

Автотесты REST API на библиотеке **REST Assured** (дз модуля 5, QA.GURU Java 44 поток).

Тестируем учебный Selenoid: **https://selenoid.qa.guru** (эндпоинт `https://selenoid.autotests.cloud` сейчас редиректит на него).

## Технологии

- Java 17, Gradle 8.6 (wrapper)
- REST Assured 6.0.0 + json-schema-validator 6.0.0
- JUnit 5.14.3

## Эндпоинты

| Метод | Путь | Auth | Что возвращает |
|---|---|---|---|
| GET | `/status` | не нужна | счётчики слотов (total/used/queued/pending, warm/hot), списки warmSlots/hotSlots, poolRouting, browsers |
| GET | `/wd/hub/status` | basic `user1/1234` | `{"value": {"message": "Selenoid <версия> built at <дата>", "ready": true}}` |

## Тесты

**StatusTests** — перенесены из занятия и адаптированы под текущий ответ сервера:
- статус 200, наличие всех ключей, согласованность счётчиков, браузеры с версиями, JSON Schema

**WdHubStatusTests** — новые тесты по заданию:
- проверка текста `Selenoid <версия> built at <дата>` в `value.message`
- проверка `value.ready == true`
- проверка JSON Schema

**SelenoidNegativeTests** — негативные проверки:
- 401 без авторизации (плюс заголовок `WWW-Authenticate`)
- 401 с неверным паролем
- 404 на несуществующий ресурс

Проверка текста версии сделана устойчивой к обновлениям сервера: ранее он отдавал
`Selenoid 1.11.3 built at ...`, сейчас — `Selenoid HEAD built at unknown`,
поэтому проверяется формат текста, а не конкретная версия.

## Запуск

```bash
./gradlew clean test
```

Требуется JDK 17.
