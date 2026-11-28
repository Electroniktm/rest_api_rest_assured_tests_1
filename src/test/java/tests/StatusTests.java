package tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasKey;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
Тесты для GET /status (общедоступный эндпоинт).
Перенесены из занятия и адаптированы под текущий ответ сервера:
счётчики слотов стали динамическими, появились warmSlots / hotSlots / poolRouting.
 */
public class StatusTests extends TestBase {

    @Test
    @DisplayName("GET /status возвращает 200")
    public void status200Test() {
        given()
                .when()
                .get("/status")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Ответ /status содержит все ожидаемые ключи")
    public void requiredKeysTest() {
        given()
                .when()
                .get("/status")
                .then()
                .statusCode(200)
                .body("", hasKey("total"))
                .body("", hasKey("used"))
                .body("", hasKey("queued"))
                .body("", hasKey("pending"))
                .body("", hasKey("warmReady"))
                .body("", hasKey("warmTotal"))
                .body("", hasKey("hotReady"))
                .body("", hasKey("hotTotal"))
                .body("", hasKey("warmSlots"))
                .body("", hasKey("hotSlots"))
                .body("", hasKey("poolRouting"))
                .body("", hasKey("browsers"));
    }

    @Test
    @DisplayName("Счётчики согласованы: total > 0, used не превышает total")
    public void countersTest() {
        Response response = given()
                .when()
                .get("/status")
                .then()
                .statusCode(200)
                .extract()
                .response();

        int total = response.path("total");
        int used = response.path("used");
        int queued = response.path("queued");
        int pending = response.path("pending");

        assertTrue(total > 0, "total должен быть больше нуля");
        assertTrue(used >= 0, "used не может быть отрицательным");
        assertTrue(queued >= 0, "queued не может быть отрицательным");
        assertTrue(pending >= 0, "pending не может быть отрицательным");
        assertTrue(used <= total, "used не может превышать total");
    }

    @Test
    @DisplayName("В /status доступны браузеры chrome и firefox с версиями")
    public void browsersTest() {
        given()
                .when()
                .get("/status")
                .then()
                .statusCode(200)
                .body("browsers", hasKey("chrome"))
                .body("browsers", hasKey("firefox"))
                .body("browsers.chrome.size()", greaterThan(0))
                .body("browsers.firefox.size()", greaterThan(0));
    }

    @Test
    @DisplayName("Ответ /status соответствует JSON Schema")
    public void statusSchemaTest() {
        given()
                .when()
                .get("/status")
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/status_response_schema.json"));
    }
}
