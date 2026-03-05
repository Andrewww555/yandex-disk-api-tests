package api;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoveResourceTest extends BaseTest {

    private String fromPath;
    private String toPath;

    @BeforeEach
    void setupTest() {
        fromPath = "disk:/move_from_" + System.currentTimeMillis();
        toPath = "disk:/move_to_" + System.currentTimeMillis();

        auth()
                .queryParam("path", fromPath)
                .when()
                .put("/resources")
                .then()
                .statusCode(201);
    }

    @AfterEach
    void cleanup() {
        if (fromPath != null) {
            deleteResourceQuietly(fromPath);
        }
        if (toPath != null) {
            deleteResourceQuietly(toPath);
        }
    }

    @Test
    @DisplayName("POST: Перемещение пустой папки (201 Created) + проверка, что ресурс появился по новому пути")
    void testMoveEmptyFolder_Success() {
        FolderCreatedResponse response = auth()
                .queryParam("from", fromPath)
                .queryParam("path", toPath)
                .queryParam("overwrite", true)
                .when()
                .post("/resources/move")
                .then()
                .statusCode(201)
                .extract()
                .as(FolderCreatedResponse.class);

        assertEquals("GET", response.getMethod());

        ResourceResponse moved = auth()
                .queryParam("path", toPath)
                .when()
                .get("/resources")
                .then()
                .statusCode(200)
                .extract()
                .as(ResourceResponse.class);

        assertEquals(toPath, moved.getPath());
    }
}
