package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

/*
Новые тесты по заданию для GET /wd/hub/status (требует basic auth).
Проверка текста сделана устойчивой к обновлениям Selenoid:
сервер ранее отдавал "Selenoid 1.11.3 built at ...", сейчас - "Selenoid HEAD built at unknown",
поэтому проверяем формат "Selenoid <версия> built at <дата>", а не конкретную версию.
 */
public class WdHubStatusTests extends TestBase {

    @Test
    @DisplayName("GET /wd/hub/status возвращает 200 и application/json")
    public void status200Test() {
        given()
                .spec(authorizedRequest)
                .when()
                .get("/wd/hub/status")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(200)
                .contentType("application/json");
    }

    @Test
    @DisplayName("Selenoid готов к работе: ready = true")
    public void readyTrueTest() {
        given()
                .spec(authorizedRequest)
                .when()
                .get("/wd/hub/status")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(200)
                .body("value.ready", is(true));
    }

    @Test
    @DisplayName("value.message содержит текст вида 'Selenoid <версия> built at <дата>'")
    public void messageTextTest() {
        given()
                .spec(authorizedRequest)
                .when()
                .get("/wd/hub/status")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(200)
                .body("value.message", startsWith("Selenoid"))
                .body("value.message", containsString("built at"));
    }

    @Test
    @DisplayName("Ответ /wd/hub/status соответствует JSON Schema")
    public void schemaTest() {
        given()
                .spec(authorizedRequest)
                .when()
                .get("/wd/hub/status")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/wd_hub_status_schema.json"));
    }
}
