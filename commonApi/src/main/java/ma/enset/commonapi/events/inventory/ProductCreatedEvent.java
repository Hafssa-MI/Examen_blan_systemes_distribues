package ma.enset.commonapi.events.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.ProductState;
import ma.enset.commonapi.events.BaseEvent;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class ProductCreatedEvent extends BaseEvent {
    private String name;
    private BigDecimal price;
    private int quantity;
    private String categoryId;
    private ProductState state;

    public ProductCreatedEvent(String id, String name, BigDecimal price, int quantity,
                               String categoryId, ProductState state) {
        super(id);
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.categoryId = categoryId;
        this.state = state;
    }
}