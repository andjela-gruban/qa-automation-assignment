package qa.api;

import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class AccountTest {

    private final AccountApi account = new AccountApi();

    @Test
    public void shouldCreateUser() {
        Credentials user = TestData.newUser();

        account.createUser(user)
                .then()
                .statusCode(201)
                .body("username", equalTo(user.userName()))
                .body("userID", notNullValue());
    }

    @Test
    public void shouldRejectDuplicateUser() {
        Credentials userDuplicate = TestData.newUser();

        account.createUser(userDuplicate)
                .then()
                .statusCode(201);

        account.createUser(userDuplicate)
                .then()
                .statusCode(406)
                .body("code", equalTo("1204"));
    }
}
