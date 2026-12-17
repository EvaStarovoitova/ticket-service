package by.ipprpo.ticket;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApplicationConfig {
    private static final Logger log = LoggerFactory.getLogger(ApplicationConfig.class);

    private final String environment;
    private final int availableTickets;
    private final int maxTicketsPerOrder;
    private final String loggingLevel;
    private final String adminCancelToken;

    private ApplicationConfig(
            String environment,
            int availableTickets,
            int maxTicketsPerOrder,
            String loggingLevel,
            String adminCancelToken) {
        this.environment = environment;
        this.availableTickets = availableTickets;
        this.maxTicketsPerOrder = maxTicketsPerOrder;
        this.loggingLevel = loggingLevel;
        this.adminCancelToken = adminCancelToken;
    }

    public static ApplicationConfig load() {
        String path = System.getProperty("app.config");
        if (path == null || path.isBlank()) {
            path = System.getenv("APP_CONFIG");
        }
        if (path == null || path.isBlank()) {
            throw fail("Не задан путь к файлу конфигурации (-Dapp.config или APP_CONFIG)");
        }

        Properties props = new Properties();
        try (InputStream in = new FileInputStream(path)) {
            props.load(in);
        } catch (IOException ex) {
            throw fail("Файл конфигурации не найден или недоступен: " + path);
        }

        String env = required(props, "app.environment");
        if (!"dev".equals(env) && !"test".equals(env)) {
            throw fail("Неподдерживаемое окружение: " + env);
        }

        int available = positiveInt(props, "tickets.available");
        int maxPerOrder = positiveInt(props, "tickets.maxPerOrder");
        String logLevel = props.getProperty("logging.level", "INFO").trim();
        if (logLevel.isBlank()) {
            logLevel = "INFO";
        }

        String token = System.getenv("ADMIN_CANCEL_TOKEN");
        log.info(
                "Конфиг загружен: env={}, available={}, maxPerOrder={}, logLevel={}, tokenPresent={}",
                env,
                available,
                maxPerOrder,
                logLevel,
                token != null && !token.isBlank());

        return new ApplicationConfig(env, available, maxPerOrder, logLevel, token);
    }

    private static String required(Properties props, String key) {
        String val = props.getProperty(key);
        if (val == null || val.isBlank()) {
            throw fail("Отсутствует обязательный параметр: " + key);
        }
        return val.trim();
    }

    private static int positiveInt(Properties props, String key) {
        String raw = required(props, key);
        try {
            int num = Integer.parseInt(raw);
            if (num <= 0) {
                throw fail("Параметр " + key + " должен быть > 0, получено: " + num);
            }
            return num;
        } catch (NumberFormatException ex) {
            throw fail("Параметр " + key + " должен быть числом, получено: " + raw);
        }
    }

    private static IllegalArgumentException fail(String message) {
        log.error(message);
        return new IllegalArgumentException(message);
    }

    public String getEnvironment() {
        return environment;
    }

    public int getAvailableTickets() {
        return availableTickets;
    }

    public int getMaxTicketsPerOrder() {
        return maxTicketsPerOrder;
    }

    public String getLoggingLevel() {
        return loggingLevel;
    }

    public boolean isAdminCancelAuthorized(String token) {
        return adminCancelToken != null && !adminCancelToken.isBlank() && adminCancelToken.equals(token);
    }
}
