package api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GetResourceTest extends BaseTest {

    @Test
    @DisplayName("GET: Успешное получение информации о корневой папке (200 OK)")
    void testGetRootFolder_Success() {
        ResourceResponse response = auth()
                .queryParam("path", "disk:/")
                .when()
                .get("/resources")
                .then()
                .statusCode(200)
                .extract()
                .as(ResourceResponse.class);

        assertEquals("disk:/", response.getPath(), "Путь должен быть disk:/");
        assertEquals("dir", response.getType(), "Тип должен быть dir (папка)");
        assertEquals("disk", response.getName(), "Имя должно быть disk");
        assertNotNull(response.getCreated(), "Дата создания должна быть");
        assertNotNull(response.getModified(), "Дата изменения должна быть");
    }

    @Test
    @DisplayName("GET: Ошибка 401 при неавторизованном запросе")
    void testGetResource_Unauthorized() {

        ErrorResponse response = invalidAuth()
                .queryParam("path", "disk:/")
                .when()
                .get("/resources")
                .then()
                .statusCode(401)
                .extract()
                .as(ErrorResponse.class);

        assertEquals("UnauthorizedError", response.getError(), "Код ошибки должен быть UnauthorizedError");
        assertEquals("Unauthorized", response.getDescription(), "Описание должно быть Unauthorized");
        assertNotNull(response.getMessage(), "Сообщение об ошибке должно быть");
    }
}