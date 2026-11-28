package tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.preemptive;
import static io.restassured.filter.log.LogDetail.METHOD;
import static io.restassured.filter.log.LogDetail.STATUS;
import static io.restassured.filter.log.LogDetail.URI;

public class TestBase {
    protected static RequestSpecification authorizedRequest;

    static {
        // компактный лог каждого запроса: метод, URI и строка статуса ответа.
        // в static-блоке, потому что RestAssured.filters() добавляет фильтры в глобальный
        // список — при вызове из @BeforeAll они бы накапливались на каждом тестовом классе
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
}
