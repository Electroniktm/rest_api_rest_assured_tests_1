package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

public class SelenoidNegativeTests extends TestBase {

    @Test
    @DisplayName("Запрос статуса без авторизации отклоняется (401)")
    public void unauthorized401Test() {
        given()
                .when()
                .get("/wd/hub/status")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(401)
                .header("WWW-Authenticate", equalTo("Basic realm=\"Selenoid\""));
    }

    @Test
    @DisplayName("Запрос с неверным паролем отклоняется (401)")
    public void wrongPassword401Test() {
        given()
                .auth().preemptive().basic("user1", "wrongpass")
                .when()
                .get("/wd/hub/status")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(401);
    }

    @Test
    @DisplayName("Несуществующий ресурс возвращает 404")
    public void notFound404Test() {
        given()
                .when()
                .get("/api/unknown-resource")
                .then()
                .log().body() // тело маленькое — показываем целиком
                .statusCode(404)
                .contentType(containsString("text/plain"))
                .body(containsString("404 page not found"));
    }
}
