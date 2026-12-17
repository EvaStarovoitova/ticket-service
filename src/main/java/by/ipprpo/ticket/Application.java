package by.ipprpo.ticket;

import by.ipprpo.ticket.model.Customer;
import by.ipprpo.ticket.model.Event;
import by.ipprpo.ticket.model.Ticket;
import by.ipprpo.ticket.repository.InMemoryTicketRepository;
import by.ipprpo.ticket.repository.TicketRepository;
import by.ipprpo.ticket.service.TicketService;

public class Application {
    public static void main(String[] args) {
        ApplicationConfig config = ApplicationConfig.load();

        TicketRepository repository = new InMemoryTicketRepository();
        TicketService service = new TicketService(repository, config);

        Event event = new Event(1, "Концерт", config.getAvailableTickets());
        Customer customer = new Customer(1, "Иван");

        System.out.println("Окружение: " + config.getEnvironment());
        System.out.println("Мест в начале: " + event.availableSeats);
        System.out.println("Лимит билетов в одном заказе: " + config.getMaxTicketsPerOrder());

        // Покупка в пределах лимита (1 билет)
        Ticket ticket = service.bookTicket(event, customer, 1);
        System.out.println("Куплен 1 билет, мест осталось: " + event.availableSeats);

        // Проверка лимита: пробуем купить 3 билета
        try {
            service.bookTicket(event, customer, 3);
            System.out.println("Куплено 3 билета, мест осталось: " + event.availableSeats);
        } catch (RuntimeException ex) {
            System.out.println("Отказ при покупке 3 билетов: " + ex.getMessage());
        }

        // Отмена с тестовым секретом из переменной окружения (сам токен не выводим!)
        String adminToken = System.getenv("ADMIN_CANCEL_TOKEN");
        try {
            service.cancelTicket(ticket.id, adminToken);
            System.out.println("Билет отменен, мест стало: " + event.availableSeats);
        } catch (SecurityException ex) {
            System.out.println("Отказ при отмене билета: " + ex.getMessage());
        }

        System.out.println("Сборка: lab8-final");
    }
}