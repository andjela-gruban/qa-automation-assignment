package qa.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AccountApi {

    public Response createUser(Credentials userCredentials) {
        return given()
                .spec(ApiSpecs.request())
                .body(userCredentials)
                .post("/Account/v1/User");
    }

    public Response generateToken(Credentials userCredentials) {
        return given()
                .spec(ApiSpecs.request())
                .body(userCredentials)
                .post("/Account/v1/GenerateToken");
    }

    public Response deleteUser(String userId, String token) {
        return given()
                .spec(ApiSpecs.request())
                .header("Authorization", "Bearer " + token)
                .delete("/Account/v1/User/" + userId);
    }

    public Response getUser(String userId, String token) {
        return given()
                .spec(ApiSpecs.request())
                .header("Authorization", "Bearer " + token)
                .get("/Account/v1/User/" + userId);
    }
}
