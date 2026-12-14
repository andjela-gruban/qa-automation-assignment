package qa.api;

public final class TestData {

    private TestData() {
    }

    public static Credentials newUser() {
        String userName = "andjela_g_" + System.nanoTime();
        return new Credentials(userName, "Test123!");
    }
}
