package by.ipprpo.ticket.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

public class TicketMetrics {

    private final PrometheusMeterRegistry registry;
    private final Counter totalOperations;
    private final Counter successOperations;
    private final Counter errorOperations;
    private final Counter ticketsSold;
    private final Counter seatTakenAttempts;

    public TicketMetrics() {
        this(new PrometheusMeterRegistry(PrometheusConfig.DEFAULT));
    }

    public TicketMetrics(final PrometheusMeterRegistry registry) {
        this.registry = registry;

        this.totalOperations = Counter.builder("application_operations_total")
                .description("Total number of ticket service operations")
                .register(registry);

        this.successOperations = Counter.builder("application_operations_success_total")
                .description("Number of successful ticket service operations")
                .register(registry);

        this.errorOperations = Counter.builder("application_operations_error_total")
                .description("Number of failed or rejected ticket service operations")
                .register(registry);

        this.ticketsSold = Counter.builder("tickets_sold_total")
                .description("Number of tickets successfully sold")
                .register(registry);

        this.seatTakenAttempts = Counter.builder("ticket_seat_taken_total")
                .description("Attempts to buy a ticket when no seats are available")
                .register(registry);
    }

    public void recordTicketSold() {
        totalOperations.increment();
        successOperations.increment();
        ticketsSold.increment();
    }

    public void recordSuccessOperation() {
        totalOperations.increment();
        successOperations.increment();
    }

    public void recordSeatTakenError() {
        totalOperations.increment();
        errorOperations.increment();
        seatTakenAttempts.increment();
    }

    public void recordErrorOperation() {
        totalOperations.increment();
        errorOperations.increment();
    }

    public String scrape() {
        return registry.scrape();
    }

    public PrometheusMeterRegistry getRegistry() {
        return registry;
    }

    public double getTotalOperationsCount() {
        return totalOperations.count();
    }

    public double getSuccessOperationsCount() {
        return successOperations.count();
    }

    public double getErrorOperationsCount() {
        return errorOperations.count();
    }

    public double getTicketsSoldCount() {
        return ticketsSold.count();
    }

    public double getSeatTakenAttemptsCount() {
        return seatTakenAttempts.count();
    }
}