package qa.api;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

public class AccountNegativeTest {

    private final AccountApi account = new AccountApi();
    private final BookStoreApi bookStore = new BookStoreApi();

    private Credentials userA;
    private Credentials userB;
    private String userIdA;
    private String userIdB;
    private String userTokenA;
    private String userTokenB;

    @BeforeMethod
    public void createUsers() {
        userA = TestData.newUser();
        userB = TestData.newUser();

        userIdA = createAndGetId(userA);
        userTokenA = getToken(userA);
        userIdB = createAndGetId(userB);
        userTokenB = getToken(userB);
    }

    @Test
    public void shouldNotReadAnotherUsersData() {
        // A pokušava da vidi podatke korisnika B
        account.getUser(userIdB, userTokenA)
                .then()
                .statusCode(401)
                .body("code", equalTo("1200"));
    }

    @Test
    public void shouldNotAddBookToAnotherUser() {
        String isbn = getFirstIsbn();

        // token A, a knjiga se dodaje korisniku B
        bookStore.addBook(userIdB, isbn, userTokenA)
                .then()
                .statusCode(401)
                .body("code", equalTo("1200"));

        account.getUser(userIdB, userTokenB)
                .then()
                .statusCode(200)
                .body("books", empty());
    }

    @Test
    public void shouldNotGenerateTokenWithWrongPassword() {
        Credentials wrongPassword = new Credentials(userA.userName(), "Wrong123!");

        account.generateToken(wrongPassword)
                .then()
                .statusCode(200)
                .body("status", equalTo("Failed"))
                .body("token", nullValue());
    }

    @AfterMethod(alwaysRun = true)
    public void deleteUsers() {
        deleteIfCreated(userIdA, userTokenA);
        deleteIfCreated(userIdB, userTokenB);
        userIdA = null;
        userIdB = null;
        userTokenA = null;
        userTokenB = null;
    }

    private String createAndGetId(Credentials user) {
        return account.createUser(user)
                .then()
                .statusCode(201)
                .extract()
                .path("userID");
    }

    private String getToken(Credentials user) {
        return account.generateToken(user)
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    private String getFirstIsbn() {
        return bookStore.getBooks()
                .then()
                .statusCode(200)
                .extract()
                .path("books[0].isbn");
    }

    private void deleteIfCreated(String userId, String token) {
        if (userId != null && token != null) {
            account.deleteUser(userId, token)
                    .then()
                    .statusCode(204);
        }
    }

}
