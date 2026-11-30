package ma.enset.commonapi.events.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.ProductState;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class ProductStateChangedEvent extends BaseEvent {
    private ProductState state;

    public ProductStateChangedEvent(String id, ProductState state) {
        super(id);
        this.state = state;
    }
}