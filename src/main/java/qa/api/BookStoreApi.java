package qa.api;

import java.util.List;
import java.util.Map;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BookStoreApi {

    public Response getBooks() {
        return given()
                .spec(ApiSpecs.request())
                .when()
                .get("/BookStore/v1/Books");
    }

    public Response addBook(String userId, String isbn, String token) {
        Map<String, Object> body = Map.of(
                "userId", userId,
                "collectionOfIsbns", List.of(Map.of("isbn", isbn)));

        return given()
                .spec(ApiSpecs.authorized(token))
                .body(body)
                .when()
                .post("/BookStore/v1/Books");
    }

    public Response replaceBook(String userId, String oldIsbn, String newIsbn, String token) {
        return given()
                .spec(ApiSpecs.authorized(token))
                .body(Map.of("userId", userId, "isbn", newIsbn))
                .when()
                .put("/BookStore/v1/Books/" + oldIsbn);
    }

    public Response removeBook(String userId, String isbn, String token) {
        return given()
                .spec(ApiSpecs.authorized(token))
                .body(Map.of("userId", userId, "isbn", isbn))
                .when()
                .delete("/BookStore/v1/Book");
    }
}
