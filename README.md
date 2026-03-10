## Yandex Disk API autotests

Пример проекта автотестов для REST API Яндекс.Диска (`https://cloud-api.yandex.net`).

### Стек

- **Java 21**
- **Maven**
- **JUnit 5**
- **RestAssured**
- **Jackson**
- **AssertJ**

### Структура тестового проекта

- `src/test/java/api/base`
    - `BaseTest` — базовый класс:
        - базовый URL `https://cloud-api.yandex.net/v1/disk`;
        - константы эндпоинтов: `ROOT_PATH`, `RESOURCES`, `RESOURCES_MOVE`;
        - хелперы авторизации: `auth()` (валидный токен), `invalidAuth()` (намеренно неверный токен);
        - общий метод очистки тестовых данных `deleteResourceQuietly(String path)`.

- `src/test/java/api/resources`
    - `GetResourceTest` — сценарии `GET /resources`:
        - успешное получение метаданных корневой папки (`200 OK`);
        - ошибка авторизации при неверном токене (`401 Unauthorized`).
    - `CreateFolderTest` — сценарии `PUT /resources`:
        - `testCreateFolder_Created` — создание новой папки (`201 Created`);
        - `testCreateFolder_ConflictOnDuplicate` — повторное создание той же папки (`409 Conflict`).
    - `DeleteResourceTest` — сценарии `DELETE /resources`:
        - удаление существующей папки (`204 No Content`);
        - удаление несуществующей папки (`404 Not Found`).
    - `MoveResourceTest` — сценарий `POST /resources/move`:
        - перемещение пустой папки на новый путь (`201 Created`) и проверка, что она появилась по новому пути.

- `src/test/java/api/model`
    - `ResourceResponse`, `ErrorResponse`, `FolderCreatedResponse` — POJO‑модели для десериализации JSON‑ответов API.

### Покрытие по HTTP‑методам

- **GET `/resources`**
    - позитив: метаданные корневой папки (`200 OK`);
    - негатив: неверный токен (`401 Unauthorized`).

- **PUT `/resources`**
    - создание новой папки (`201 Created`);
    - конфликт при повторном создании той же папки (`409 Conflict`).

- **POST `/resources/move`**
    - перемещение пустой папки на новый путь (`201 Created`);
    - последующая проверка через `GET /resources`, что ресурс доступен по новому пути.

- **DELETE `/resources`**
    - удаление существующей папки (`204 No Content`);
    - попытка удалить несуществующую папку (`404 Not Found`).

### Как запустить тесты локально

1. Получите OAuth‑токен Яндекс.Диска в полигоне.
2. Откройте файл `src/test/java/api/base/BaseTest.java` и найдите константу  
   `protected static final String TOKEN = "Вставьте ваш токен";`  
   Подставьте вместо строки `"Вставьте ваш токен"` ваш реальный токен.
3. В корне проекта выполните команду `mvn clean test`.

### Как запустить отдельные тесты

- Запуск одного тестового класса:  
  `mvn -Dtest=GetResourceTest test`

- Запуск одного тестового метода:  
  `mvn -Dtest=CreateFolderTest#testCreateFolder_Created test`

### Замечания

- Тесты создают/перемещают/удаляют только тестовые папки с уникальными именами (`disk:/...<timestamp>`), чтобы не пересекаться с существующими данными.
- Очистка тестовых данных вынесена в базовый класс (`deleteResourceQuietly`), чтобы не дублировать логику удаления и одинаково обрабатывать коды `204` и `404` в `@AfterEach`.