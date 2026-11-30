package ma.enset.commonapi.events.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.dtos.order.OrderLineDTO;
import ma.enset.commonapi.enums.OrderStatus;
import ma.enset.commonapi.events.BaseEvent;

import java.time.LocalDate;
import java.util.List;

@Getter
@NoArgsConstructor
public class OrderCreatedEvent extends BaseEvent {
    private String customerId;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private List<OrderLineDTO> lines;

    public OrderCreatedEvent(String id, String customerId, LocalDate orderDate, LocalDate deliveryDate,
                             String deliveryAddress, OrderStatus status, List<OrderLineDTO> lines) {
        super(id);
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryAddress = deliveryAddress;
        this.status = status;
        this.lines = lines;
    }
}