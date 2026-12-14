package qa.api;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class BookStoreFlowTest {

    private final AccountApi account = new AccountApi();
    private final Credentials user = TestData.newUser();
    private final BookStoreApi bookStore = new BookStoreApi();
    private String userId;
    private String token;
    private String firstIsbn;
    private String secondIsbn;

    @Test
    public void shouldCreateUser() {
        userId = account.createUser(user)
                .then()
                .log().body() // brisi
                .statusCode(201)
                .extract().path("userID");
    }

    @Test(dependsOnMethods = "shouldCreateUser")
    public void shouldAuthenticateUser() {
        token = account.generateToken(user)
                .then()
                .log().body() // brisi
                .statusCode(200)
                .body("status", equalTo("Success"))
                .extract().path("token");
    }

    @Test(dependsOnMethods = "shouldAuthenticateUser")
    public void shouldGetBooks() {
        Response response = bookStore.getBooks();
        response
                .then()
                .log().body() // brisi
                .statusCode(200);

        firstIsbn = response.path("books[0].isbn");
        secondIsbn = response.path("books[1].isbn");
    }

    @AfterClass(alwaysRun = true)
    public void deleteUser() {
        if (token != null) {
            account.deleteUser(userId, token)
                    .then()
                    .log().status() // brisi
                    .statusCode(204);
            System.out.println("User deleted: " + user.userName());
        }
    }
}