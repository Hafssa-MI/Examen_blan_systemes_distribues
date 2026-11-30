package ma.enset.commonapi.events.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.ProductState;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class StockUpdatedEvent extends BaseEvent {
    private int quantity;
    private ProductState state;

    public StockUpdatedEvent(String id, int quantity, ProductState state) {
        super(id);
        this.quantity = quantity;
        this.state = state;
    }
}