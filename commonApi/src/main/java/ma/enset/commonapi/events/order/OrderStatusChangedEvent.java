package ma.enset.commonapi.events.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.OrderStatus;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class OrderStatusChangedEvent extends BaseEvent {
    private OrderStatus status;

    public OrderStatusChangedEvent(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }
}