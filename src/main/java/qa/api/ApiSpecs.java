package qa.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import qa.Config;

import static org.hamcrest.Matchers.equalTo;

public final class ApiSpecs {

    private static final String BASE_URL = Config.get("base.url");

    private ApiSpecs() {
    }

    public static RequestSpecification request() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }

    public static ResponseSpecification error(int status, String errorCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(status)
                .expectBody("code", equalTo(errorCode))
                .build();
    }

    public static RequestSpecification authorized(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(request())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }
}
