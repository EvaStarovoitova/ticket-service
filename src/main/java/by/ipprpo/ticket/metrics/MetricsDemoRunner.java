package by.ipprpo.ticket.metrics;

import java.io.IOException;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MetricsDemoRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(MetricsDemoRunner.class);
    private static final int DEFAULT_PORT = 8081;

    private MetricsDemoRunner() {
    }

    public static void main(final String[] args) throws IOException {
        TicketMetrics metrics = new TicketMetrics();
        MetricsHttpServer server = new MetricsHttpServer(DEFAULT_PORT, metrics);
        server.start();

        LOGGER.info("HTTP endpoint started at http://localhost:{}/metrics", DEFAULT_PORT);

        // Демонстрация изменения метрик при операциях продажи билетов:
        // 1) Успешная покупка билета (2 раза)
        metrics.recordTicketSold();
        metrics.recordTicketSold();

        // 2) Попытка купить билет, когда нет свободных мест / место занято (1 раз)
        metrics.recordSeatTakenError();

        // 3) Ошибка при некорректных данных (1 раз)
        metrics.recordErrorOperation();

        // Дополнительно для эксперимента:
        //metrics.recordTicketSold();
        //metrics.recordSeatTakenError();
        //metrics.recordErrorOperation();

        LOGGER.info(
                "Metrics updated: total={}, success={}, error={}, sold={}, seatTaken={}",
                metrics.getTotalOperationsCount(),
                metrics.getSuccessOperationsCount(),
                metrics.getErrorOperationsCount(),
                metrics.getTicketsSoldCount(),
                metrics.getSeatTakenAttemptsCount()
        );

        LOGGER.info("Open http://localhost:{}/metrics in browser and press Enter to stop...",
                DEFAULT_PORT);
        try (Scanner scanner = new Scanner(System.in)) {
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        } finally {
            server.stop();
            LOGGER.info("HTTP endpoint stopped.");
        }
    }
}