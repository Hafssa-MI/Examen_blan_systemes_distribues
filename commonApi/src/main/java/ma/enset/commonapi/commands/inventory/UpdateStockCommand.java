package ma.enset.commonapi.commands.inventory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;

@Getter
@NoArgsConstructor
public class UpdateStockCommand extends BaseCommand {
    private int quantity;

    public UpdateStockCommand(String id, int quantity) {
        super(id);
        this.quantity = quantity;
    }
}