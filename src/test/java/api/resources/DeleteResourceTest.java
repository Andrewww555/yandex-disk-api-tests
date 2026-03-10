package api.resources;

import api.base.BaseTest;
import api.model.ErrorResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DeleteResourceTest extends BaseTest {

    private String folderPath;

    @BeforeEach
    void setupTest() {
        folderPath = ROOT_PATH + "delete_test_" + System.currentTimeMillis();

        auth()
                .queryParam("path", folderPath)
                .when()
                .put(RESOURCES)
                .then()
                .statusCode(201);
    }

    @AfterEach
    void cleanup() {
        // отдельный метод cleanup в BaseTest уже сам знает, что делать
        if (folderPath != null) {
            deleteResourceQuietly(folderPath);
        }
    }

    @Test
    @DisplayName("DELETE: Удаление пустой папки (204 No Content)")
    void testDeleteFolder_Success() {
        auth()
                .queryParam("path", folderPath)
                .queryParam("permanently", true)
                .when()
                .delete(RESOURCES)
                .then()
                .statusCode(204);

        folderPath = null;
    }

    @Test
    @DisplayName("DELETE: Удаление несуществующей папки (404 Not Found)")
    void testDeleteNonExistentFolder_NotFound() {
        String nonExistentPath = ROOT_PATH + "this_folder_does_not_exist_12345";

        ErrorResponse response = auth()
                .queryParam("path", nonExistentPath)
                .queryParam("permanently", true)
                .when()
                .delete(RESOURCES)
                .then()
                .statusCode(404)
                .extract()
                .as(ErrorResponse.class);

        assertThat(response.getError()).contains("Error");
        assertThat(response.getMessage()).isNotBlank();
    }
}

