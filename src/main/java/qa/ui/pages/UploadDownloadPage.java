package qa.ui.pages;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.openqa.selenium.By;

import qa.ui.UiConfig;

public class UploadDownloadPage extends BasePage {
    private static final String URL = UiConfig.BASE_URL + "/upload-download";
    private static final By UPLOAD_INPUT = By.id("uploadFile");
    private static final By UPLOADED_PATH = By.id("uploadedFilePath");
    private static final By DOWNLOAD_BUTTON = By.id("downloadButton");

    public void open() {
        driver.get(URL);
    }

    public void upload(Path file) {
        waitForVisible(UPLOAD_INPUT).sendKeys(file.toAbsolutePath().toString());
    }

    public String getUploadedPath() {
        return getText(UPLOADED_PATH);
    }

    public byte[] getExpectedContent() {
        String href = waitForVisible(DOWNLOAD_BUTTON).getDomAttribute("href");
        String base64 = href.substring(href.indexOf(",") + 1);
        return Base64.getMimeDecoder().decode(base64);
    }

    public Path download() throws IOException {
        Path file = UiConfig.DOWNLOAD_DIR.resolve("sampleFile.jpeg");
        Files.deleteIfExists(file);

        click(DOWNLOAD_BUTTON);
        waitUntil(d -> isDownloaded(file));
        return file;
    }

    private static boolean isDownloaded(Path file) {
        try {
            return Files.exists(file)
                    && Files.size(file) > 0
                    && !Files.exists(Path.of(file + ".part"));
        } catch (IOException e) {
            return false;
        }
    }
}
