package qa.ui;

import org.testng.annotations.AfterMethod;

public abstract class BaseTest {

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quitDriver();
    }
}