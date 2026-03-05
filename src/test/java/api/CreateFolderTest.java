package api;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CreateFolderTest extends BaseTest {

    private String path;

    @AfterEach
    void cleanup() {
        if (path != null) {
            deleteResourceQuietly(path);
        }
    }

    @Test
    @DisplayName("PUT: Создание папки и проверка защиты от дублирования (201 -> 409)")
    void testCreateFolder_AndVerifyConflict() {
        path = "disk:/test_folder_" + System.currentTimeMillis();

        FolderCreatedResponse createResponse = auth()
                .queryParam("path", path)
                .when()
                .put("/resources")
                .then()
                .statusCode(201)
                .extract()
                .as(FolderCreatedResponse.class);

        assertEquals("GET", createResponse.getMethod());
        assertNotNull(createResponse.getHref());

        ErrorResponse errorResponse = auth()
                .queryParam("path", path) // Тот же самый путь!
                .when()
                .put("/resources")
                .then()
                .statusCode(409) // Ожидаем конфликт
                .extract()
                .as(ErrorResponse.class);

        assertEquals("DiskPathPointsToExistentDirectoryError", errorResponse.getError());
        assertNotNull(errorResponse.getMessage());
    }
}