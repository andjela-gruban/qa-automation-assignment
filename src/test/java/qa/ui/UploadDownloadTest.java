package qa.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.Assert;
import org.testng.annotations.Test;

import qa.ui.pages.UploadDownloadPage;

public class UploadDownloadTest extends BaseTest {

    @Test
    public void shouldUploadFile() {
        UploadDownloadPage page = new UploadDownloadPage();
        Path file = Path.of("src/test/resources/files/sample.txt");

        page.open();
        page.upload(file);

        Assert.assertTrue(page.getUploadedPath().endsWith("sample.txt"));
    }

    @Test
    public void shouldDownloadFileWithCorrectContent() throws IOException {
        UploadDownloadPage page = new UploadDownloadPage();

        page.open();
        byte[] expected = page.getExpectedContent();
        Path file = page.download();

        Assert.assertEquals(Files.readAllBytes(file), expected);
    }
}
