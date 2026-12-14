package qa.ui;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

public class WebTablesTest {

    @Test
    public void shouldOpenWebTablesPage() {
        DriverManager.getDriver().get("https://demoqa.com/webtables");

        Assert.assertTrue(DriverManager.getDriver().getCurrentUrl().contains("webtables"));
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quitDriver();
    }
}