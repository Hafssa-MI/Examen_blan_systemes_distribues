package ma.enset.orderservice.query.handlers;

import ma.enset.commonapi.events.order.OrderCreatedEvent;
import ma.enset.commonapi.events.order.OrderStatusChangedEvent;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class OrderEventHandler {

    private final OrderRepository repository;

    public OrderEventHandler(OrderRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        Order order = new Order();
        order.setId(event.getId());
        order.setCustomerId(event.getCustomerId());
        order.setOrderDate(event.getOrderDate());
        order.setDeliveryDate(event.getDeliveryDate());
        order.setDeliveryAddress(event.getDeliveryAddress());
        order.setStatus(event.getStatus());
        event.getLines().forEach(dto -> {
            OrderLine line = new OrderLine();
            line.setId(dto.getId());
            line.setProductId(dto.getProductId());
            line.setQuantity(dto.getQuantity());
            line.setUnitPrice(dto.getUnitPrice());
            line.setDiscount(dto.getDiscount());
            line.setOrder(order);
            order.getLines().add(line);
        });
        repository.save(order);
    }

    @EventHandler
    public void on(OrderStatusChangedEvent event) {
        repository.findById(event.getId()).ifPresent(order -> {
            order.setStatus(event.getStatus());
            repository.save(order);
        });
    }
}