package qa.ui;

import java.nio.file.Path;
import java.time.Duration;

import qa.Config;

public final class UiConfig {
    public static final String BASE_URL = Config.get("base.url");
    public static final Duration TIMEOUT = Duration.ofSeconds(Long.parseLong(Config.get("timeout.seconds")));
    public static final Path DOWNLOAD_DIR = Path.of("target", "downloads");

    private UiConfig() {
    }
}
