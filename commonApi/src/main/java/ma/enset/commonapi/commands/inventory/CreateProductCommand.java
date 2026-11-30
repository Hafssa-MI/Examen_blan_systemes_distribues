package ma.enset.commonapi.commands.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class CreateProductCommand extends BaseCommand {
    private String name;
    private BigDecimal price;
    private int quantity;
    private String categoryId;

    public CreateProductCommand(String id, String name, BigDecimal price, int quantity, String categoryId) {
        super(id);
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.categoryId = categoryId;
    }
}