package qa.ui;

import java.nio.file.Path;

public final class UiConfig {
    public static final String BASE_URL = "https://demoqa.com";
    public static final Path DOWNLOAD_DIR = Path.of("target", "downloads");

    private UiConfig() {}
}
