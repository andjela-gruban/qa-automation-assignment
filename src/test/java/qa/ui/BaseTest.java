package qa.ui;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

public abstract class BaseTest {

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) throws IOException {
        try {
            if (result.getStatus() == ITestResult.FAILURE && DriverManager.hasDriver()) {
                takeScreenshot(result.getName());
            }
        } finally {
            DriverManager.quitDriver();
        }
    }

    private void takeScreenshot(String testName) throws IOException {
        byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                .getScreenshotAs(OutputType.BYTES);
        Path target = Path.of("target", "screenshots", testName + ".png");

        Files.createDirectories(target.getParent());
        Files.write(target, screenshot);
        Allure.addAttachment("Screenshot", "image/png",
                new ByteArrayInputStream(screenshot), "png");
    }
}
