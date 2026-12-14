package qa.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BookStoreApi {

    public Response getBooks() {
        return given()
                .spec(ApiSpecs.request())
                .get("/BookStore/v1/Books");
    }
}
