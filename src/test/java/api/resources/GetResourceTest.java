package api.resources;

import api.base.BaseTest;
import api.model.ErrorResponse;
import api.model.ResourceResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class GetResourceTest extends BaseTest {

    @Test
    @DisplayName("GET: Успешное получение информации о корневой папке (200 OK)")
    void testGetRootFolder_Success() {
        ResourceResponse response = auth()
                .queryParam("path", ROOT_PATH)
                .when()
                .get(RESOURCES)
                .then()
                .statusCode(200)
                .extract()
                .as(ResourceResponse.class);

        assertThat(response.getPath()).isEqualTo(ROOT_PATH);
        assertThat(response.getType()).isEqualTo("dir");
        assertThat(response.getName()).isEqualTo("disk");
        assertThat(response.getCreated()).isNotBlank();
        assertThat(response.getModified()).isNotBlank();
    }

    @Test
    @DisplayName("GET: Ошибка 401 при неавторизованном запросе")
    void testGetResource_Unauthorized() {
        ErrorResponse response = invalidAuth()
                .queryParam("path", ROOT_PATH)
                .when()
                .get(RESOURCES)
                .then()
                .statusCode(401)
                .extract()
                .as(ErrorResponse.class);

        assertThat(response.getError()).isEqualTo("UnauthorizedError");
        assertThat(response.getDescription()).isEqualTo("Unauthorized");
        assertThat(response.getMessage()).isNotBlank();
    }
}

