package tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.preemptive;

public class TestBase {
    protected static RequestSpecification authorizedRequest;

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "https://selenoid.qa.guru";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        authorizedRequest = new RequestSpecBuilder()
                .setAuth(preemptive().basic("user1", "1234"))
                .build();
    }
}
