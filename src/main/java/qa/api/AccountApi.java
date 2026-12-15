package qa.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AccountApi {

    public Response createUser(Credentials userCredentials) {
        return given()
                .spec(ApiSpecs.request())
                .body(userCredentials)
                .when()
                .post("/Account/v1/User");
    }

    public Response generateToken(Credentials userCredentials) {
        return given()
                .spec(ApiSpecs.request())
                .body(userCredentials)
                .when()
                .post("/Account/v1/GenerateToken");
    }

    public Response isAuthorized(Credentials userCredentials) {
        return given()
                .spec(ApiSpecs.request())
                .body(userCredentials)
                .when()
                .post("/Account/v1/Authorized");
    }

    public Response deleteUser(String userId, String token) {
        return given()
                .spec(ApiSpecs.authorized(token))
                .when()
                .delete("/Account/v1/User/" + userId);
    }

    public Response getUser(String userId, String token) {
        return given()
                .spec(ApiSpecs.authorized(token))
                .when()
                .get("/Account/v1/User/" + userId);
    }
}
