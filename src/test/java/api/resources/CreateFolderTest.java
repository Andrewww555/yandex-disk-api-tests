package api.resources;

import api.base.BaseTest;
import api.model.ErrorResponse;
import api.model.FolderCreatedResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateFolderTest extends BaseTest {

    private String path;

    @AfterEach
    void cleanup() {
        if (path != null) {
            deleteResourceQuietly(path);
        }
    }

    @Test
    @DisplayName("PUT: Создание папки (201 Created)")
    void testCreateFolder_Created() {
        path = "disk:/test_folder_" + System.currentTimeMillis();

        FolderCreatedResponse response = auth()
                .queryParam("path", path)
                .when()
                .put(RESOURCES)
                .then()
                .statusCode(201)
                .extract()
                .as(FolderCreatedResponse.class);

        assertThat(response.getMethod()).isEqualTo("GET");
        assertThat(response.getHref()).isNotBlank();
    }

    @Test
    @DisplayName("PUT: Повторное создание той же папки -> 409 Conflict")
    void testCreateFolder_ConflictOnDuplicate() {
        path = "disk:/test_folder_" + System.currentTimeMillis();

        // Сначала создаём папку
        auth()
                .queryParam("path", path)
                .when()
                .put(RESOURCES)
                .then()
                .statusCode(201);

        // Затем создаём её же повторно и ожидаем 409
        ErrorResponse errorResponse = auth()
                .queryParam("path", path) // Тот же самый путь!
                .when()
                .put(RESOURCES)
                .then()
                .statusCode(409) // Ожидаем конфликт
                .extract()
                .as(ErrorResponse.class);

        assertThat(errorResponse.getError())
                .isEqualTo("DiskPathPointsToExistentDirectoryError");
        assertThat(errorResponse.getMessage())
                .isNotBlank();
    }
}