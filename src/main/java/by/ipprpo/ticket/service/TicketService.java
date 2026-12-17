package by.ipprpo.ticket.service;

import by.ipprpo.ticket.ApplicationConfig;
import by.ipprpo.ticket.model.Customer;
import by.ipprpo.ticket.model.Event;
import by.ipprpo.ticket.model.Ticket;
import by.ipprpo.ticket.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private final TicketRepository repository;
    private final ApplicationConfig config;
    private int ticketCounter = 1;

    public TicketService(TicketRepository repository) {
        this(repository, null);
    }

    public TicketService(TicketRepository repository, ApplicationConfig config) {
        this.repository = repository;
        this.config = config;
    }

    public Ticket bookTicket(Event event, Customer customer) {
        return bookTicket(event, customer, 1);
    }

    public Ticket bookTicket(Event event, Customer customer, int quantity) {
        if (event == null || customer == null) {
            log.error("Ошибка покупки билета: событие или покупатель не заданы (null)");
            throw new IllegalArgumentException("Событие и покупатель не могут быть null!");
        }
        if (quantity <= 0) {
            log.warn("Некорректное количество билетов в заказе: quantity={}", quantity);
            throw new IllegalArgumentException("Количество билетов должно быть больше нуля!");
        }

        if (config != null && quantity > config.getMaxTicketsPerOrder()) {
            log.warn(
                    "Превышен лимит билетов в одном заказе ({}): запрошено={}, eventId={}",
                    config.getMaxTicketsPerOrder(),
                    quantity,
                    event.id);
            throw new IllegalStateException(
                    "Превышен максимальный лимит билетов в одном заказе: "
                            + config.getMaxTicketsPerOrder());
        }

        log.info(
                "Запрос на покупку билетов: eventId={}, customerId={}, quantity={}",
                event.id,
                customer.id,
                quantity);

        if (event.availableSeats < quantity) {
            log.warn(
                    "Недостаточно доступных мест: eventId={}, запрошено={}, доступно={}",
                    event.id,
                    quantity,
                    event.availableSeats);
            throw new RuntimeException("Нет мест!");
        }

        event.availableSeats -= quantity;
        Ticket lastTicket = null;
        for (int i = 0; i < quantity; i++) {
            Ticket ticket = new Ticket(ticketCounter++, event, customer);
            repository.save(ticket);
            lastTicket = ticket;
        }

        log.info(
                "Оформлено билетов: {}, последний ticketId={}, осталось мест: {}",
                quantity,
                lastTicket.id,
                event.availableSeats);
        return lastTicket;
    }

    public void cancelTicket(int ticketId) {
        cancelTicketInternal(ticketId, null, false);
    }

    public void cancelTicket(int ticketId, String adminToken) {
        cancelTicketInternal(ticketId, adminToken, true);
    }

    private void cancelTicketInternal(int ticketId, String adminToken, boolean requireTokenWhenConfigured) {
        if (requireTokenWhenConfigured && config != null && !config.isAdminCancelAuthorized(adminToken)) {
            log.warn("Отклонена попытка отмены билета ticketId={}: неверный или отсутствующий токен", ticketId);
            throw new SecurityException("Нет прав для отмены заказа: некорректный тестовый ключ доступа");
        }

        Ticket ticket = repository.findById(ticketId);
        if (ticket == null || ticket.isCancelled) {
            log.error("Ошибка отмены билета: ticketId={} не найден или уже отменен", ticketId);
            throw new RuntimeException("Билет не найден или уже отменен!");
        }
        ticket.isCancelled = true;
        ticket.event.availableSeats++;
        log.info("Билет ticketId={} отменен. Свободных мест: {}", ticketId, ticket.event.availableSeats);
    }
}