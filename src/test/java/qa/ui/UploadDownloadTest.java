package qa.ui;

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
}
