package qa.ui.pages;

import java.nio.file.Path;
import org.openqa.selenium.By;

import qa.ui.UiConfig;

public class UploadDownloadPage extends BasePage {
    private static final String URL = UiConfig.BASE_URL + "/upload-download";
    private static final By UPLOAD_INPUT = By.id("uploadFile");
    private static final By UPLOADED_PATH = By.id("uploadedFilePath");

    public void open() {
        driver.get(URL);
    }

    public void upload(Path file) {
        waitForVisible(UPLOAD_INPUT).sendKeys(file.toAbsolutePath().toString());
    }

    public String getUploadedPath() {
        return getText(UPLOADED_PATH);
    }
}