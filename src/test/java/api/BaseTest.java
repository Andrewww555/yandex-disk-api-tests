package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static final String TOKEN = "Вставьте ваш токен";
    private static final String INVALID_TOKEN = "invalid_token_123";
    private static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification auth() {
        return given()
                .header("Authorization", "OAuth " + TOKEN) // Используем константу
                .accept(ContentType.JSON);
    }

    protected RequestSpecification invalidAuth() {
        return given()
                .header("Authorization", "OAuth " + INVALID_TOKEN)
                .accept(ContentType.JSON);
    }

    protected void deleteResourceQuietly(String path) {
        int statusCode = auth()
                .queryParam("path", path)
                .queryParam("permanently", true)
                .when()
                .delete("/resources")
                .then()
                .extract()
                .statusCode();

        if (statusCode != 204 && statusCode != 404) {
            throw new AssertionError("Unexpected status code on cleanup delete: " + statusCode);
        }
    }
}