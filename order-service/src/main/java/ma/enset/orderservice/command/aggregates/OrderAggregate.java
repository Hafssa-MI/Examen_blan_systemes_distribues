package ma.enset.orderservice.command.aggregates;

import ma.enset.commonapi.commands.order.ChangeOrderStatusCommand;
import ma.enset.commonapi.commands.order.CreateOrderCommand;
import ma.enset.commonapi.enums.OrderStatus;
import ma.enset.commonapi.events.order.OrderCreatedEvent;
import ma.enset.commonapi.events.order.OrderStatusChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDate;

@Aggregate
public class OrderAggregate {

    @AggregateIdentifier
    private String id;
    private OrderStatus status;

    protected OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.getLines() == null || command.getLines().isEmpty()) {
            throw new IllegalArgumentException("La commande doit avoir au moins une ligne");
        }
        if (command.getLines().stream()
                .anyMatch(l -> l.getQuantity() <= 0 || l.getUnitPrice() == null)) {
            throw new IllegalArgumentException("Ligne de commande invalide");
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.getId(), command.getCustomerId(), LocalDate.now(),
                command.getDeliveryDate(), command.getDeliveryAddress(),
                OrderStatus.CREATED, command.getLines()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.id = event.getId();
        this.status = event.getStatus();
    }

    @CommandHandler
    public String handle(ChangeOrderStatusCommand command) {
        OrderStatus next = command.getStatus();
        boolean allowed = switch (status) {
            case CREATED -> next == OrderStatus.ACTIVATED || next == OrderStatus.CANCELLED;
            case ACTIVATED -> next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
            case PREPARING -> next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            default -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + next);
        }
        AggregateLifecycle.apply(new OrderStatusChangedEvent(command.getId(), next));
        return command.getId();
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.getStatus();
    }
}