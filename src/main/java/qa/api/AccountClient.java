package qa.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AccountClient {

    public Response createUser(Credentials credentials) {
        return given()
                .spec(ApiSpecs.request())
                .body(credentials)
                .post("/Account/v1/User");
    }
}
