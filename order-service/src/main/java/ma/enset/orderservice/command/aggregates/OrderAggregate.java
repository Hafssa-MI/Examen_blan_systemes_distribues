package ma.enset.orderservice.command.aggregates;

import ma.enset.commonapi.commands.order.*;
import ma.enset.commonapi.dtos.order.OrderLineDTO;
import ma.enset.commonapi.enums.OrderStatus;
import ma.enset.commonapi.events.order.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.Date;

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
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLineDTO line : command.getLines()) {
            if (line.getQuantity() <= 0 || line.getUnitPrice() == null) {
                throw new IllegalArgumentException("Ligne de commande invalide");
            }
            BigDecimal discount = line.getDiscount() == null ? BigDecimal.ZERO : line.getDiscount();
            total = total.add(line.getUnitPrice()
                    .multiply(BigDecimal.valueOf(line.getQuantity()))
                    .multiply(BigDecimal.ONE.subtract(discount)));
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(
                command.getId(), command.getCustomerId(), command.getDeliveryAddress(),
                new Date(), command.getLines(), total));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.id = event.getId();
        this.status = OrderStatus.CREATED;
    }

    @CommandHandler
    public String handle(ChangeOrderStatusCommand command) {
        OrderStatus next = command.getStatus();
        boolean allowed = switch (status) {
            case CREATED -> next == OrderStatus.ACTIVATED || next == OrderStatus.CANCELLED;
            case ACTIVATED -> next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
            case PREPARING -> next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + next);
        }
        AggregateLifecycle.apply(new OrderStatusChangedEvent(command.getId(), next, new Date()));
        return command.getId();
    }

    @EventSourcingHandler
    public void on(OrderStatusChangedEvent event) {
        this.status = event.getStatus();
    }
}