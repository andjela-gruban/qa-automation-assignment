package qa.api;

import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import java.util.List;
import java.util.Map;

public class BookStoreApi {

    public Response getBooks() {
        return given()
                .spec(ApiSpecs.request())
                .get("/BookStore/v1/Books");
    }

    public Response addBook(String userId, String isbn, String token) {
        Map<String, Object> body = Map.of(
                "userId", userId,
                "collectionOfIsbns", List.of(Map.of("isbn", isbn)));

        return given()
                .spec(ApiSpecs.request())
                .header("Authorization", "Bearer " + token)
                .body(body)
                .post("/BookStore/v1/Books");
    }

    public Response replaceBook(String userId, String oldIsbn, String newIsbn, String token) {
        return given()
                .spec(ApiSpecs.request())
                .header("Authorization", "Bearer " + token)
                .body(Map.of("userId", userId, "isbn", newIsbn))
                .put("/BookStore/v1/Books/" + oldIsbn);
    }

    public Response removeBook(String userId, String isbn, String token) {
        return given()
                .spec(ApiSpecs.request())
                .header("Authorization", "Bearer " + token)
                .body(Map.of("userId", userId, "isbn", isbn))
                .delete("/BookStore/v1/Book");
    }
}
