package api.resources;

import api.base.BaseTest;
import api.model.FolderCreatedResponse;
import api.model.ResourceResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class MoveResourceTest extends BaseTest {

    private String fromPath;
    private String toPath;

    @BeforeEach
    void setupTest() {
        fromPath = ROOT_PATH + "move_from_" + System.currentTimeMillis();
        toPath = ROOT_PATH + "move_to_" + System.currentTimeMillis();

        auth()
                .queryParam("path", fromPath)
                .when()
                .put(RESOURCES)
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
    @DisplayName("POST: Перемещение пустой папки (201 Created) и проверка по новому пути")
    void testMoveEmptyFolder_Success() {
        FolderCreatedResponse response = auth()
                .queryParam("from", fromPath)
                .queryParam("path", toPath)
                .queryParam("overwrite", true)
                .when()
                .post(RESOURCES_MOVE)
                .then()
                .statusCode(201)
                .extract()
                .as(FolderCreatedResponse.class);

        assertThat(response.getMethod()).isEqualTo("GET");

        ResourceResponse moved = auth()
                .queryParam("path", toPath)
                .when()
                .get(RESOURCES)
                .then()
                .statusCode(200)
                .extract()
                .as(ResourceResponse.class);

        assertThat(moved.getPath()).isEqualTo(toPath);
    }
}

