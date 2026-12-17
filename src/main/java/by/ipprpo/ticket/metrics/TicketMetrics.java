package by.ipprpo.ticket.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

public class TicketMetrics {

    private final PrometheusMeterRegistry registry =
            new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    private final Counter totalOperations = register(
            "application_operations_total",
            "Total number of ticket service operations");
    private final Counter successOperations = register(
            "application_operations_success_total",
            "Number of successful ticket service operations");
    private final Counter errorOperations = register(
            "application_operations_error_total",
            "Number of failed or rejected ticket service operations");
    private final Counter ticketsSold = register(
            "tickets_sold_total",
            "Number of tickets successfully sold");
    private final Counter seatTakenAttempts = register(
            "ticket_seat_taken_total",
            "Attempts to buy a ticket when no seats are available");

    private Counter register(final String name, final String description) {
        return Counter.builder(name)
                .description(description)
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