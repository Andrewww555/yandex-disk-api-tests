package api.base;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

/**
 * Базовый класс для API-тестов Яндекс.Диска.
 * Содержит общие константы, настройки RestAssured и хелперы авторизации / очистки.
 */
public abstract class BaseTest {

    // Общие константы по проекту
    protected static final String BASE_URL = "https://cloud-api.yandex.net/v1/disk";
    protected static final String ROOT_PATH = "disk:/";
    protected static final String RESOURCES = "/resources";
    protected static final String RESOURCES_MOVE = "/resources/move";

    // Для простоты тестового задания токен задаётся константой.
    // На реальном проекте его лучше брать из env / системных свойств.
    protected static final String TOKEN = "Вставьте ваш токен";
    private static final String INVALID_TOKEN = "invalid_token_123";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /**
     * Запрос с валидной авторизацией.
     */
    protected RequestSpecification auth() {
        return given()
                .header("Authorization", "OAuth " + TOKEN)
                .accept(ContentType.JSON);
    }

    /**
     * Запрос с невалидной авторизацией.
     */
    protected RequestSpecification invalidAuth() {
        return given()
                .header("Authorization", "OAuth " + INVALID_TOKEN)
                .accept(ContentType.JSON);
    }

    /**
     * Удаление ресурса, используемое только для очистки тестовых данных.
     * 204 — удалили успешно, 404 — ресурса уже нет (для cleanup это нормально).
     */
    protected void deleteResourceQuietly(String path) {
        int statusCode = auth()
                .queryParam("path", path)
                .queryParam("permanently", true)
                .when()
                .delete(RESOURCES)
                .then()
                .extract()
                .statusCode();

        if (statusCode != 204 && statusCode != 404) {
            throw new AssertionError("Unexpected status code on cleanup delete: " + statusCode);
        }
    }
}

