package api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeleteResourceTest extends BaseTest {

    private String folderPath;

    @BeforeEach
    void setupTest() {
        folderPath = "disk:/delete_test_" + System.currentTimeMillis();

        auth()
                .queryParam("path", folderPath)
                .when()
                .put("/resources")
                .then()
                .statusCode(201);
    }

    @AfterEach
    void cleanup() {
        if (folderPath != null) {
            deleteResourceQuietly(folderPath);
        }
    }

    @Test
    @DisplayName("DELETE: Удаление папки с Яндекс.Диска")
    void testDeleteFolder() {
        auth()
                .queryParam("path", folderPath)
                .queryParam("permanently", true)
                .when()
                .delete("/resources")
                .then()
                .statusCode(204);

        folderPath = null;
    }

    @Test
    @DisplayName("DELETE: Удаление несуществующей папки (ошибка 404)")
    void testDeleteNonExistentFolder() {
        String nonExistentPath = "disk:/this_folder_does_not_exist_12345";

        ErrorResponse response = auth()
                .queryParam("path", nonExistentPath)
                .queryParam("permanently", true)
                .when()
                .delete("/resources")
                .then()
                .statusCode(404)
                .extract()
                .as(ErrorResponse.class);

        assertNotNull(response.getError());
        assertTrue(response.getError().contains("Error"));
    }
}