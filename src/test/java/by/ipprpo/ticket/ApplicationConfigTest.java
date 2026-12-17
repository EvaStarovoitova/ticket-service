package by.ipprpo.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationConfigTest {

    @TempDir
    Path tempDir;

    @AfterEach
    void clearConfigProperty() {
        System.clearProperty("app.config");
    }

    @Test
    void loadsValidConfigAndDefaultLogLevel() throws IOException {
        Path file = tempDir.resolve("valid.properties");
        Files.writeString(
                file,
                "app.environment=dev\n"
                        + "tickets.available=5\n"
                        + "tickets.maxPerOrder=2\n");
        System.setProperty("app.config", file.toString());

        ApplicationConfig config = ApplicationConfig.load();

        assertEquals("dev", config.getEnvironment());
        assertEquals(5, config.getAvailableTickets());
        assertEquals(2, config.getMaxTicketsPerOrder());
        assertEquals("INFO", config.getLoggingLevel());
    }

    @Test
    void failsWhenConfigFileDoesNotExist() {
        System.setProperty("app.config", tempDir.resolve("no-such-file.properties").toString());

        assertThrows(IllegalArgumentException.class, ApplicationConfig::load);
    }

    @Test
    void failsWhenRequiredParameterIsMissing() throws IOException {
        Path file = tempDir.resolve("missing-param.properties");
        Files.writeString(
                file,
                "app.environment=test\n"
                        + "tickets.available=20\n");
        System.setProperty("app.config", file.toString());

        assertThrows(IllegalArgumentException.class, ApplicationConfig::load);
    }

    @Test
    void failsWhenNumberIsText() throws IOException {
        Path file = tempDir.resolve("text-number.properties");
        Files.writeString(
                file,
                "app.environment=test\n"
                        + "tickets.available=abc\n"
                        + "tickets.maxPerOrder=4\n");
        System.setProperty("app.config", file.toString());

        assertThrows(IllegalArgumentException.class, ApplicationConfig::load);
    }

    @Test
    void failsWhenTicketsAvailableIsNegativeOrZeroLimit() throws IOException {
        Path file = tempDir.resolve("invalid-values.properties");
        Files.writeString(
                file,
                "app.environment=dev\n"
                        + "tickets.available=-3\n"
                        + "tickets.maxPerOrder=0\n");
        System.setProperty("app.config", file.toString());

        assertThrows(IllegalArgumentException.class, ApplicationConfig::load);
    }

    @Test
    void failsWhenEnvironmentIsUnsupported() throws IOException {
        Path file = tempDir.resolve("bad-env.properties");
        Files.writeString(
                file,
                "app.environment=prod\n"
                        + "tickets.available=10\n"
                        + "tickets.maxPerOrder=2\n");
        System.setProperty("app.config", file.toString());

        assertThrows(IllegalArgumentException.class, ApplicationConfig::load);
    }
}