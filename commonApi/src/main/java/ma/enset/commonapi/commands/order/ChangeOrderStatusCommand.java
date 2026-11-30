package ma.enset.commonapi.commands.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;
import ma.enset.commonapi.enums.OrderStatus;

@Getter
@NoArgsConstructor
public class ChangeOrderStatusCommand extends BaseCommand {
    private OrderStatus status;

    public ChangeOrderStatusCommand(String id, OrderStatus status) {
        super(id);
        this.status = status;
    }
}